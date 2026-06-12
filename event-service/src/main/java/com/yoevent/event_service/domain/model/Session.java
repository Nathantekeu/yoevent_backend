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
/** Domain model: Session. Pure POJO — no framework dependencies. */
public class Session {
    private UUID tenantId;


    private UUID sessionId;

    private Event event;

    private Track track;

    private String title;

    private String description;

    private String type;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer maxCapacity;

    private Boolean isRecorded;

    private String recordingUrl;

    private String coverImage;

    private UUID locationId;

}