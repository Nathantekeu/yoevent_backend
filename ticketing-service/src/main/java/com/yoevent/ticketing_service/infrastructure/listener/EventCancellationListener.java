package com.yoevent.ticketing_service.infrastructure.listener;

import com.yoevent.ticketing_service.infrastructure.persistence.entity.Order;
import com.yoevent.ticketing_service.infrastructure.persistence.entity.Registration;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.OrderRepository;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.RegistrationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventCancellationListener {

    private final RegistrationRepository registrationRepository;
    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${services.payment.url}")
    private String paymentServiceUrl;

    @KafkaListener(topics = "event-cancelled", groupId = "ticketing-service-group")
    @Transactional
    public void handleEventCancelled(String payload) {
        log.info("Received event-cancelled: {}", payload);
        try {
            UUID eventId = extractUUID(payload, "eventId");
            UUID tenantId = extractUUID(payload, "tenantId");
            boolean isPaid = extractBoolean(payload, "isPaid");
            String eventTitle = extractString(payload, "title");

            if (eventId == null) {
                log.warn("Could not parse eventId from event-cancelled payload: {}", payload);
                return;
            }

            // Cancel all registrations for this event
            List<Registration> registrations = registrationRepository.findByEventId(eventId);
            for (Registration reg : registrations) {
                reg.setStatus("CANCELLED");
                registrationRepository.save(reg);
            }
            log.info("Cancelled {} registration(s) for event {}", registrations.size(), eventId);

            // Publish attendee notification event so notification-service can email each attendee
            if (!registrations.isEmpty()) {
                publishAttendeeNotification(eventId, tenantId, eventTitle, isPaid, registrations);
            }

            // Only process refunds for paid events
            if (isPaid) {
                List<Order> orders = orderRepository.findByEventId(eventId);
                log.info("Processing refunds for {} order(s) under event {}", orders.size(), eventId);
                for (Order order : orders) {
                    processRefundsForOrder(order);
                }
            }
        } catch (Exception e) {
            log.error("Failed to process event-cancelled payload: {}", payload, e);
        }
    }

    private void processRefundsForOrder(Order order) {
        try {
            String paymentsUrl = paymentServiceUrl + "/api/v1/payments/by-order/" + order.getOrderId();
            ResponseEntity<PaymentDto[]> response = restTemplate.getForEntity(paymentsUrl, PaymentDto[].class);
            PaymentDto[] payments = response.getBody();
            if (payments == null) return;

            for (PaymentDto payment : payments) {
                if (!"SUCCESSFUL".equalsIgnoreCase(payment.status)) {
                    continue;
                }
                RefundDto refund = new RefundDto(
                        payment.paymentId,
                        payment.amount,
                        "Event cancelled by organizer"
                );
                try {
                    restTemplate.postForObject(paymentServiceUrl + "/api/v1/refunds", refund, Object.class);
                    log.info("Refund issued for payment {} on order {}", payment.paymentId, order.getOrderId());
                } catch (Exception e) {
                    log.error("Failed to create refund for payment {} on order {}: {}",
                            payment.paymentId, order.getOrderId(), e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("Failed to fetch payments for order {}: {}", order.getOrderId(), e.getMessage());
        }
    }

    private void publishAttendeeNotification(UUID eventId, UUID tenantId, String eventTitle,
                                              boolean isPaid, List<Registration> registrations) {
        try {
            String userIdsJson = registrations.stream()
                    .filter(r -> r.getUserId() != null)
                    .map(r -> "\"" + r.getUserId() + "\"")
                    .collect(Collectors.joining(",", "[", "]"));
            String safeTitle = eventTitle != null ? eventTitle.replace("\"", "\\\"") : "";
            String payload = String.format(
                    "{\"eventId\":\"%s\",\"tenantId\":\"%s\",\"eventTitle\":\"%s\",\"isPaid\":%b,\"userIds\":%s}",
                    eventId,
                    tenantId != null ? tenantId : "",
                    safeTitle,
                    isPaid,
                    userIdsJson
            );
            kafkaTemplate.send("attendee-notification", eventId.toString(), payload);
            log.info("Published attendee-notification for event {} with {} attendee(s)", eventId, registrations.size());
        } catch (Exception e) {
            log.error("Failed to publish attendee-notification for event {}", eventId, e);
        }
    }

    private UUID extractUUID(String json, String field) {
        Pattern p = Pattern.compile("\"" + field + "\":\"([^\"]+)\"");
        Matcher m = p.matcher(json);
        return m.find() ? UUID.fromString(m.group(1)) : null;
    }

    private String extractString(String json, String field) {
        Pattern p = Pattern.compile("\"" + field + "\":\"([^\"]*)\"");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : "";
    }

    private boolean extractBoolean(String json, String field) {
        Pattern p = Pattern.compile("\"" + field + "\":(true|false)");
        Matcher m = p.matcher(json);
        return m.find() && Boolean.parseBoolean(m.group(1));
    }

    // Minimal client DTOs — mirrors only the fields we need from payment-service responses
    private static class PaymentDto {
        public UUID paymentId;
        public BigDecimal amount;
        public String status;
    }

    private static class RefundDto {
        public UUID paymentId;
        public BigDecimal amount;
        public String reason;

        RefundDto(UUID paymentId, BigDecimal amount, String reason) {
            this.paymentId = paymentId;
            this.amount = amount;
            this.reason = reason;
        }
    }
}
