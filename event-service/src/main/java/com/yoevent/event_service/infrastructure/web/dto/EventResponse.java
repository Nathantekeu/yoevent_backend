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
public class EventResponse {
    private UUID eventId;
    private UUID tenantId;
    private UUID organizerId;
    private UUID eventTypeId;
    private UUID categoryId;
    private String title;
    private String description;
    private String format;
    private String status;
    private String visibility;
    private String coverImage;
    private Integer maxCapacity;
    private Boolean isPaid;
    private String currency;
    private LocalDateTime createdAt;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private java.util.List<EventSectionResponse> sections;
}