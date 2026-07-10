package com.yoevent.event_service.application.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventSectionResponse {
    private UUID sectionId;
    private UUID tenantId;
    private UUID eventId;
    private String title;
    private String imageUrl;
    private String content;
    private Integer displayOrder;
    private String sectionType;
    private String status;
}
