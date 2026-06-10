package com.yoevent.notification_service.application.service;

import com.yoevent.events.AttendeeNotificationEvent;
import com.yoevent.events.RegistrationConfirmedEvent;
import com.yoevent.events.SponsorAcceptedEvent;
import com.yoevent.events.SubscriptionPaymentSuccessfulEvent;
import com.yoevent.events.VolunteerAcceptedEvent;
import com.yoevent.notification_service.domain.model.Notification;
import com.yoevent.notification_service.domain.port.in.NotificationUseCase;
import com.yoevent.notification_service.domain.port.out.NotificationRepositoryPort;
import com.yoevent.notification_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.notification_service.infrastructure.web.dto.NotificationRequest;
import com.yoevent.notification_service.infrastructure.web.dto.NotificationResponse;
import com.yoevent.notification_service.infrastructure.web.mapper.NotificationMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService implements NotificationUseCase {

    private final NotificationRepositoryPort repository;
    private final JavaMailSender mailSender;
    private final RestTemplate restTemplate;

    @Value("${services.auth.url}")
    private String authServiceUrl;

    @Value("${mail.from:noreply@yoevent.com}")
    private String mailFrom;

    @Override
    public List<NotificationResponse> findAll() {
        return repository.findAll().stream()
                .map(NotificationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public NotificationResponse findById(UUID id) {
        Notification notification = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + id));
        return NotificationMapper.toDto(notification);
    }

    @Override
    public NotificationResponse save(NotificationRequest request) {
        Notification saved = repository.save(NotificationMapper.toDomain(request));
        return NotificationMapper.toDto(saved);
    }

    @Override
    public NotificationResponse update(UUID id, NotificationRequest request) {
        repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + id));
        Notification updated = NotificationMapper.toDomain(request);
        updated.setNotificationId(id);
        return NotificationMapper.toDto(repository.save(updated));
    }

    @Override
    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Notification not found with id: " + id);
        }
        repository.deleteById(id);
    }

    @Override
    public void handleSubscriptionPaymentSuccessful(SubscriptionPaymentSuccessfulEvent event) {
        UUID tenantId = UUID.fromString(event.getTenantId());
        BigDecimal amount = event.getAmount() != null ? event.getAmount() : BigDecimal.ZERO;
        String currency = event.getCurrency() != null ? event.getCurrency() : "XAF";

        String workspaceName = fetchTenantName(tenantId);
        UserInfo owner = fetchTenantOwner(tenantId);

        if (owner.email != null) {
            sendSubscriptionReceiptEmail(owner, workspaceName, amount, currency);
        }

        saveNotification(Notification.builder()
                .tenantId(tenantId)
                .userId(owner.userId)
                .type("SUBSCRIPTION_SUCCESSFUL")
                .title("Subscription Upgraded")
                .message(String.format("Successfully upgraded subscription plan. Charge of %.2f %s was successful.",
                        amount.doubleValue(), currency))
                .isRead(false)
                .sentAt(LocalDateTime.now())
                .build());
    }

    @Override
    public void handleAttendeeNotification(AttendeeNotificationEvent event) {
        UUID eventId = UUID.fromString(event.getEventId());
        UUID tenantId = parseUuidOrNull(event.getTenantId());
        String title = event.getTitle() != null ? event.getTitle() : "an event";
        boolean isPaid = Boolean.TRUE.equals(event.getIsPaid());

        if (event.getUserIds() == null || event.getUserIds().isEmpty()) {
            log.warn("No userIds in attendee-notification payload for event {}", eventId);
            return;
        }

        String subject = "Important: \"" + title + "\" has been cancelled";
        String body = buildCancellationEmailBody(title, isPaid);

        for (String userIdStr : event.getUserIds()) {
            UUID userId = UUID.fromString(userIdStr);
            notifyCancelledAttendee(userId, tenantId, eventId, title, subject, body, isPaid);
        }
    }

    @Override
    public void handleRegistrationConfirmed(RegistrationConfirmedEvent event) {
        UUID registrationId = UUID.fromString(event.getRegistrationId());
        UUID userId = UUID.fromString(event.getUserId());
        UUID tenantId = parseUuidOrNull(event.getTenantId());
        String ticketName = event.getTicketName() != null ? event.getTicketName() : "Ticket";
        double price = event.getPrice();
        String confCode = event.getConfirmationCode() != null ? event.getConfirmationCode() : "";

        UserInfo user = fetchUser(userId);
        if (user.email != null) {
            sendRegistrationConfirmationEmail(user, ticketName, price, confCode, registrationId);
        }

        String message = price > 0
                ? String.format("You're registered for \"%s\" (%.0f XAF). Confirmation: %s", ticketName, price, confCode)
                : String.format("You're registered for \"%s\". Confirmation: %s", ticketName, confCode);

        saveNotification(Notification.builder()
                .tenantId(tenantId)
                .userId(userId)
                .type("REGISTRATION_CONFIRMED")
                .title("Registration Confirmed")
                .message(message)
                .isRead(false)
                .sentAt(LocalDateTime.now())
                .build());
    }

    @Override
    public void handleVolunteerAccepted(VolunteerAcceptedEvent event) {
        String email = event.getEmail();
        String name = event.getName() != null ? event.getName() : "Volunteer";
        String role = event.getRole() != null ? event.getRole() : "Volunteer";

        if (email != null && !email.isBlank()) {
            try {
                SimpleMailMessage msg = new SimpleMailMessage();
                msg.setFrom(mailFrom);
                msg.setTo(email);
                msg.setSubject("Volunteer Application Approved! 🌟");
                msg.setText("Hi " + name + ",\n\n"
                        + "Congratulations! Your application to volunteer as a \"" + role + "\" has been approved!\n\n"
                        + "Thank you for choosing to support this event. The organizer will get in touch with you shortly.\n\n"
                        + "If you have any questions, feel free to reply to this email.\n\n"
                        + "Best regards,\nThe YoEvent Team");
                mailSender.send(msg);
                log.info("Volunteer acceptance email sent to {} for connection {}", email, event.getConnectionId());
            } catch (Exception e) {
                log.error("Failed to send volunteer acceptance email to {}: {}", email, e.getMessage());
            }
        }

        if (event.getConnectionId() != null && !event.getConnectionId().isBlank()) {
            saveNotification(Notification.builder()
                    .type("VOLUNTEER_ACCEPTED")
                    .title("Volunteer Application Approved")
                    .message(String.format("Your volunteer application for role \"%s\" has been approved.", role))
                    .isRead(false)
                    .sentAt(LocalDateTime.now())
                    .build());
        }
    }

    @Override
    public void handleSponsorAccepted(SponsorAcceptedEvent event) {
        String email = event.getEmail();
        String companyName = event.getCompanyName() != null ? event.getCompanyName()
                : (event.getName() != null ? event.getName() : "Company");
        String contactName = event.getContactName() != null ? event.getContactName() : "Sponsor";

        if (email != null && !email.isBlank()) {
            try {
                SimpleMailMessage msg = new SimpleMailMessage();
                msg.setFrom(mailFrom);
                msg.setTo(email);
                msg.setSubject("Sponsorship Application Approved! 🚀");
                msg.setText("Hi " + contactName + ",\n\n"
                        + "Congratulations! Your sponsorship application for \"" + companyName + "\" has been approved!\n\n"
                        + "We are thrilled to partner with you for this event.\n\n"
                        + "If you have any questions, feel free to reply to this email.\n\n"
                        + "Best regards,\nThe YoEvent Team");
                mailSender.send(msg);
                log.info("Sponsor acceptance email sent to {} for sponsor {}", email, event.getSponsorId());
            } catch (Exception e) {
                log.error("Failed to send sponsor acceptance email to {}: {}", email, e.getMessage());
            }
        }

        if (event.getSponsorId() != null && !event.getSponsorId().isBlank()) {
            saveNotification(Notification.builder()
                    .type("SPONSOR_ACCEPTED")
                    .title("Sponsorship Approved")
                    .message(String.format("Sponsorship application for company \"%s\" has been approved.", companyName))
                    .isRead(false)
                    .sentAt(LocalDateTime.now())
                    .build());
        }
    }

    private void notifyCancelledAttendee(UUID userId, UUID tenantId, UUID eventId,
                                         String title, String subject, String body, boolean isPaid) {
        UserInfo user = fetchUser(userId);
        if (user.email != null) {
            try {
                SimpleMailMessage msg = new SimpleMailMessage();
                msg.setFrom(mailFrom.isBlank() ? "noreply@yoevent.com" : mailFrom);
                msg.setTo(user.email);
                msg.setSubject(subject);
                msg.setText(body);
                mailSender.send(msg);
                log.info("Cancellation email sent to {} for event {}", user.email, eventId);
            } catch (Exception e) {
                log.error("Failed to send cancellation email to {} for event {}: {}", user.email, eventId, e.getMessage());
            }
        }

        saveNotification(Notification.builder()
                .tenantId(tenantId)
                .userId(userId)
                .type("EVENT_CANCELLED")
                .title("Event Cancelled: " + title)
                .message(isPaid
                        ? "The event \"" + title + "\" has been cancelled. A refund has been initiated for your ticket."
                        : "The event \"" + title + "\" has been cancelled.")
                .isRead(false)
                .sentAt(LocalDateTime.now())
                .build());
    }

    private void sendSubscriptionReceiptEmail(UserInfo owner, String workspaceName,
                                              BigDecimal amount, String currency) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(mailFrom);
            msg.setTo(owner.email);
            msg.setSubject("Subscription Payment Receipt - YoEvent 🧾");
            msg.setText("Hi " + owner.firstName + ",\n\n"
                    + "Thank you for your payment! Here is your transaction receipt for \"" + workspaceName + "\":\n\n"
                    + "  Transaction:     Subscription Plan Upgrade\n"
                    + String.format("  Amount:          %.2f %s%n", amount.doubleValue(), currency)
                    + "  Status:          SUCCESSFUL\n\n"
                    + "Your organization's dashboard plan features have been unlocked and are now active.\n\n"
                    + "Best regards,\nThe YoEvent Team");
            mailSender.send(msg);
            log.info("Subscription payment receipt email sent to {}", owner.email);
        } catch (Exception e) {
            log.error("Failed to send subscription receipt email to {}: {}", owner.email, e.getMessage());
        }
    }

    private void sendRegistrationConfirmationEmail(UserInfo user, String ticketName,
                                                   double price, String confCode, UUID registrationId) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(mailFrom);
            msg.setTo(user.email);
            msg.setSubject("Your ticket is confirmed! 🎟");
            msg.setText(buildConfirmationBody(user.firstName, ticketName, price, confCode));
            mailSender.send(msg);
            log.info("Registration confirmation email sent to {} (registration {})", user.email, registrationId);
        } catch (Exception e) {
            log.error("Failed to send confirmation email to {} for registration {}: {}",
                    user.email, registrationId, e.getMessage());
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

    private String buildCancellationEmailBody(String title, boolean isPaid) {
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

    private void saveNotification(Notification notification) {
        try {
            repository.save(notification);
        } catch (Exception e) {
            log.error("Failed to save notification: {}", e.getMessage());
        }
    }

    private String fetchTenantName(UUID tenantId) {
        try {
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> tenant = restTemplate.getForObject(
                    authServiceUrl + "/api/v1/tenants/" + tenantId, java.util.Map.class);
            if (tenant != null && tenant.get("name") != null) {
                return tenant.get("name").toString();
            }
        } catch (Exception e) {
            log.warn("Could not fetch tenant details for tenant ID {}: {}", tenantId, e.getMessage());
        }
        return "Your Workspace";
    }

    private UserInfo fetchTenantOwner(UUID tenantId) {
        UserInfo info = new UserInfo();
        info.firstName = "Organizer";
        try {
            @SuppressWarnings("unchecked")
            java.util.List<java.util.Map<String, Object>> users = restTemplate.getForObject(
                    authServiceUrl + "/api/v1/users", java.util.List.class);
            if (users != null) {
                for (java.util.Map<String, Object> u : users) {
                    String userTenantId = (String) u.get("tenantId");
                    if (userTenantId != null && userTenantId.equals(tenantId.toString())) {
                        info.email = (String) u.get("email");
                        info.firstName = (String) u.get("firstName");
                        String userIdStr = (String) u.get("userId");
                        if (userIdStr != null) {
                            info.userId = UUID.fromString(userIdStr);
                        }
                        break;
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Could not fetch users list to find tenant owner: {}", e.getMessage());
        }
        return info;
    }

    private UserInfo fetchUser(UUID userId) {
        UserInfo info = new UserInfo();
        info.firstName = "Attendee";
        try {
            UserDto user = restTemplate.getForObject(authServiceUrl + "/api/v1/users/" + userId, UserDto.class);
            if (user != null) {
                if (user.email != null && !user.email.isBlank()) {
                    info.email = user.email;
                }
                if (user.firstName != null && !user.firstName.isBlank()) {
                    info.firstName = user.firstName;
                }
            }
        } catch (Exception e) {
            log.warn("Could not fetch user details for {}: {}", userId, e.getMessage());
        }
        return info;
    }

    private UUID parseUuidOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return UUID.fromString(value);
    }

    private static class UserInfo {
        UUID userId;
        String email;
        String firstName;
    }

    private static class UserDto {
        public String email;
        public String firstName;
    }
}
