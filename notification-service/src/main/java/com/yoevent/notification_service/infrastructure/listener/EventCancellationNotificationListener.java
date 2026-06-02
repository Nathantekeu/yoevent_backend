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
public class EventCancellationNotificationListener {

    private final NotificationRepository notificationRepository;
    private final JavaMailSender mailSender;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${services.auth.url}")
    private String authServiceUrl;

    @Value("${mail.from:noreply@yoevent.com}")
    private String mailFrom;

    @KafkaListener(topics = "attendee-notification", groupId = "notification-service-group")
    public void handleAttendeeNotification(String payload) {
        log.info("Received attendee-notification: {}", payload);
        try {
            JsonNode root = objectMapper.readTree(payload);

            UUID eventId   = UUID.fromString(root.path("eventId").asText());
            String tenantIdText = root.path("tenantId").asText("");
            UUID tenantId  = tenantIdText.isBlank() ? null : UUID.fromString(tenantIdText);
            String title   = root.path("eventTitle").asText("an event");
            boolean isPaid = root.path("isPaid").asBoolean(false);
            JsonNode userIds = root.path("userIds");

            if (!userIds.isArray()) {
                log.warn("No userIds array in attendee-notification payload for event {}", eventId);
                return;
            }

            String subject = "Important: \"" + title + "\" has been cancelled";
            String body = buildEmailBody(title, isPaid);

            for (JsonNode userIdNode : userIds) {
                UUID userId = UUID.fromString(userIdNode.asText());
                notifyUser(userId, tenantId, eventId, title, subject, body, isPaid);
            }

        } catch (Exception e) {
            log.error("Failed to process attendee-notification payload: {}", payload, e);
        }
    }

    private void notifyUser(UUID userId, UUID tenantId, UUID eventId,
                             String title, String subject, String body, boolean isPaid) {
        // Fetch user email from auth-service
        String email = null;
        try {
            String url = authServiceUrl + "/api/v1/users/" + userId;
            UserDto user = restTemplate.getForObject(url, UserDto.class);
            if (user != null && user.email != null && !user.email.isBlank()) {
                email = user.email;
            }
        } catch (Exception e) {
            log.warn("Could not fetch email for user {}: {}", userId, e.getMessage());
        }

        // Send email if we have an address and mail is configured
        if (email != null) {
            try {
                SimpleMailMessage msg = new SimpleMailMessage();
                msg.setFrom(mailFrom.isBlank() ? "noreply@yoevent.com" : mailFrom);
                msg.setTo(email);
                msg.setSubject(subject);
                msg.setText(body);
                mailSender.send(msg);
                log.info("Cancellation email sent to {} for event {}", email, eventId);
            } catch (Exception e) {
                log.error("Failed to send cancellation email to {} for event {}: {}", email, eventId, e.getMessage());
            }
        }

        // Save in-app notification record regardless of email outcome
        try {
            Notification notification = Notification.builder()
                    .tenantId(tenantId)
                    .userId(userId)
                    .type("EVENT_CANCELLED")
                    .title("Event Cancelled: " + title)
                    .message(isPaid
                            ? "The event \"" + title + "\" has been cancelled. A refund has been initiated for your ticket."
                            : "The event \"" + title + "\" has been cancelled.")
                    .isRead(false)
                    .sentAt(LocalDateTime.now())
                    .build();
            notificationRepository.save(notification);
        } catch (Exception e) {
            log.error("Failed to save notification record for user {}: {}", userId, e.getMessage());
        }
    }

    private String buildEmailBody(String title, boolean isPaid) {
        StringBuilder sb = new StringBuilder();
        sb.append("We're sorry to inform you that the event \"").append(title).append("\" has been cancelled.\n\n");
        if (isPaid) {
            sb.append("Since you purchased a ticket, a full refund has been initiated. ")
              .append("Please allow 5–10 business days for the amount to appear in your account.\n\n");
        }
        sb.append("We apologise for any inconvenience caused.\n\n")
          .append("— The YoEvent Team");
        return sb.toString();
    }

    // Minimal DTO mirroring auth-service UserResponse
    private static class UserDto {
        public String email;
    }
}
