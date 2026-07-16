package com.yoevent.event_service.domain.model;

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
/** Domain model: Event. Pure POJO — no framework dependencies. */
public class Event {

    private UUID eventId;

    private UUID tenantId;

    private UUID organizerId;

    private EventType eventType;

    private EventCategory eventCategory;

    private String title;

    private String description;

    private String format;

    private String status;

    private String visibility;

    private String coverImage;

    private Integer maxCapacity;

    private Integer maxExhibitors;

    private Boolean isPaid;

    private String currency;

    private String themes;

    private String motto;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime publishedAt;

}