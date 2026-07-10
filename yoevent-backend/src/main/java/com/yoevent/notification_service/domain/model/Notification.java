package com.yoevent.notification_service.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
/** Domain model: Notification. Pure POJO — no framework dependencies. */
public class Notification {

    private UUID notificationId;

    private UUID tenantId;

    private UUID userId;

    private String type;

    private String title;

    private String message;

    private Boolean isRead;

    private LocalDateTime sentAt;

}