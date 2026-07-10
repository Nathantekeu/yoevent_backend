package com.yoevent.event_service.domain.model;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
/** Domain model: EventSection. Pure POJO — no framework dependencies. */
public class EventSection {

    private UUID sectionId;

    private UUID tenantId;

    private Event event;

    private String title;

    private String imageUrl;

    private String content;

    private Integer displayOrder;

    private String sectionType;

    private String status;
}
