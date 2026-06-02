package com.yoevent.notification_service.infrastructure.web.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;
import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    private UUID notificationId;
    private UUID tenantId;
    private UUID userId;
    private String type;
    private String title;
    private String message;
    private Boolean isRead;
    private LocalDateTime sentAt;
}