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
/** Domain model: EventSettings. Pure POJO — no framework dependencies. */
public class EventSettings {
    private UUID tenantId;


    private UUID settingId;

    private Event event;

    private Boolean allowWaitlist;

    private Boolean requireApproval;

    private Boolean showAttendeeCount;

    private Boolean enableNetworking;

    private Boolean enableLiveStream;

    private String customFields;

}