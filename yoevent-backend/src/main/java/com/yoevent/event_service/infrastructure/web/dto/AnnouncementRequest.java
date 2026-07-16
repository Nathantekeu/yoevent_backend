package com.yoevent.event_service.infrastructure.web.dto;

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
public class AnnouncementRequest {
    private UUID eventId;
    private UUID sessionId;
    private UUID authorId;
    private String title;
    private String content;
    private LocalDateTime publishedAt;
    private Boolean isPinned;
    private String type;
    private UUID locationId;
}