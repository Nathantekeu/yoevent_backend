package com.yoevent.notification_service.infrastructure.listener;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yoevent.notification_service.infrastructure.persistence.entity.Notification;
import com.yoevent.notification_service.infrastructure.persistence.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class RegistrationConfirmationListener {

    private final NotificationRepository notificationRepository;
    private final JavaMailSender mailSender;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${services.auth.url}")
    private String authServiceUrl;

    @Value("${mail.from:noreply@yoevent.com}")
    private String mailFrom;

    @KafkaListener(topics = "registration-confirmed", groupId = "notification-service-group")
    public void handleRegistrationConfirmed(String payload) {
        log.info("Received registration-confirmed: {}", payload);
        try {
            JsonNode root = objectMapper.readTree(payload);

            UUID registrationId = UUID.fromString(root.path("registrationId").asText());
            UUID userId         = UUID.fromString(root.path("userId").asText());
            String tenantIdStr  = root.path("tenantId").asText("");
            UUID tenantId       = tenantIdStr.isBlank() ? null : UUID.fromString(tenantIdStr);
            String ticketName   = root.path("ticketName").asText("Ticket");
            double price        = root.path("price").asDouble(0.0);
            String confCode     = root.path("confirmationCode").asText("");

            // Fetch user email from auth-service
            String email = null;
            String firstName = "Attendee";
            try {
                UserDto user = restTemplate.getForObject(
                        authServiceUrl + "/api/v1/users/" + userId, UserDto.class);
                if (user != null) {
                    if (user.email != null && !user.email.isBlank()) email = user.email;
                    if (user.firstName != null && !user.firstName.isBlank()) firstName = user.firstName;
                }
            } catch (Exception e) {
                log.warn("Could not fetch user details for {}: {}", userId, e.getMessage());
            }

            // Send confirmation email
            if (email != null) {
                try {
                    SimpleMailMessage msg = new SimpleMailMessage();
                    msg.setFrom(mailFrom);
                    msg.setTo(email);
                    msg.setSubject("Your ticket is confirmed! 🎟");
                    msg.setText(buildConfirmationBody(firstName, ticketName, price, confCode));
                    mailSender.send(msg);
                    log.info("Registration confirmation email sent to {} (registration {})", email, registrationId);
                } catch (Exception e) {
                    log.error("Failed to send confirmation email to {} for registration {}: {}", email, registrationId, e.getMessage());
                }
            }

            // Save in-app notification
            try {
                String message = price > 0
                        ? String.format("You're registered for \"%s\" (%.0f XAF). Confirmation: %s", ticketName, price, confCode)
                        : String.format("You're registered for \"%s\". Confirmation: %s", ticketName, confCode);

                Notification notification = Notification.builder()
                        .tenantId(tenantId)
                        .userId(userId)
                        .type("REGISTRATION_CONFIRMED")
                        .title("Registration Confirmed")
                        .message(message)
                        .isRead(false)
                        .sentAt(LocalDateTime.now())
                        .build();
                if (notification != null) {
                    notificationRepository.save(notification);
                }
            } catch (Exception e) {
                log.error("Failed to save notification record for user {}: {}", userId, e.getMessage());
            }

        } catch (Exception e) {
            log.error("Failed to process registration-confirmed payload: {}", payload, e);
        }
    }

    private String buildConfirmationBody(String firstName, String ticketName, double price, String confCode) {
        StringBuilder sb = new StringBuilder();
        sb.append("Hi ").append(firstName).append(",\n\n");
        sb.append("Great news — your registration is confirmed!\n\n");
        sb.append("  Ticket:             ").append(ticketName).append("\n");
        if (price > 0) {
            sb.append(String.format("  Amount paid:        %.0f XAF%n", price));
        } else {
            sb.append("  Amount:             Free\n");
        }
        if (!confCode.isBlank()) {
            sb.append("  Confirmation code:  ").append(confCode).append("\n");
        }
        sb.append("\nYou can view your tickets anytime from your YoEvent dashboard.\n\n");
        sb.append("See you at the event!\n");
        sb.append("— The YoEvent Team");
        return sb.toString();
    }

    private static class UserDto {
        public String email;
        public String firstName;
    }
}
