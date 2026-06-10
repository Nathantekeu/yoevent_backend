package com.yoevent.ticketing_service.infrastructure.listener;

import com.yoevent.events.AttendeeNotificationEvent;
import com.yoevent.events.EventCancelledEvent;
import com.yoevent.events.EventJsonMapper;
import com.yoevent.events.KafkaTopics;
import com.yoevent.ticketing_service.domain.model.Order;
import com.yoevent.ticketing_service.domain.model.Registration;
import com.yoevent.ticketing_service.domain.port.out.EventPublisherPort;
import com.yoevent.ticketing_service.domain.port.out.OrderRepositoryPort;
import com.yoevent.ticketing_service.domain.port.out.PaymentServicePort;
import com.yoevent.ticketing_service.domain.port.out.RegistrationRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventCancellationListener {

    private final RegistrationRepositoryPort registrationRepository;
    private final OrderRepositoryPort orderRepository;
    private final PaymentServicePort paymentServicePort;
    private final EventPublisherPort eventPublisher;

    @KafkaListener(topics = KafkaTopics.EVENT_CANCELLED, groupId = "ticketing-service-group")
    @Transactional
    public void handleEventCancelled(String payload) {
        log.info("Received event-cancelled: {}", payload);
        try {
            EventCancelledEvent event = EventJsonMapper.fromJson(payload, EventCancelledEvent.class);
            UUID eventId = event.getEventId() != null ? UUID.fromString(event.getEventId()) : null;
            UUID tenantId = event.getTenantId() != null ? UUID.fromString(event.getTenantId()) : null;
            boolean isPaid = Boolean.TRUE.equals(event.getIsPaid());
            String eventTitle = event.getTitle();

            if (eventId == null) {
                log.warn("Could not parse eventId from event-cancelled payload: {}", payload);
                return;
            }

            List<Registration> registrations = registrationRepository.findByEventId(eventId);
            for (Registration reg : registrations) {
                reg.setStatus("CANCELLED");
                registrationRepository.save(reg);
            }
            log.info("Cancelled {} registration(s) for event {}", registrations.size(), eventId);

            if (!registrations.isEmpty()) {
                publishAttendeeNotification(eventId, tenantId, eventTitle, isPaid, registrations);
            }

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
            List<PaymentServicePort.PaymentInfo> payments =
                    paymentServicePort.findSuccessfulPaymentsByOrderId(order.getOrderId());
            for (PaymentServicePort.PaymentInfo payment : payments) {
                try {
                    paymentServicePort.createRefund(payment.paymentId(), payment.amount(), "Event cancelled by organizer");
                    log.info("Refund issued for payment {} on order {}", payment.paymentId(), order.getOrderId());
                } catch (Exception e) {
                    log.error("Failed to create refund for payment {} on order {}: {}",
                            payment.paymentId(), order.getOrderId(), e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("Failed to fetch payments for order {}: {}", order.getOrderId(), e.getMessage());
        }
    }

    private void publishAttendeeNotification(UUID eventId, UUID tenantId, String eventTitle,
                                             boolean isPaid, List<Registration> registrations) {
        List<String> userIds = registrations.stream()
                .filter(r -> r.getUserId() != null)
                .map(r -> r.getUserId().toString())
                .collect(Collectors.toList());

        eventPublisher.publishAttendeeNotification(AttendeeNotificationEvent.builder()
                .eventId(eventId.toString())
                .tenantId(tenantId != null ? tenantId.toString() : null)
                .title(eventTitle)
                .isPaid(isPaid)
                .userIds(userIds)
                .build());
    }
}
