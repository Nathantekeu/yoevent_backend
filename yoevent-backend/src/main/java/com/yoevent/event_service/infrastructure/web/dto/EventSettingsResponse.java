package com.yoevent.event_service.infrastructure.web.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventSettingsResponse {
    private UUID settingId;
    private UUID eventId;
    private Boolean allowWaitlist;
    private Boolean requireApproval;
    private Boolean showAttendeeCount;
    private Boolean enableNetworking;
    private Boolean enableLiveStream;
    private String customFields;
    private UUID tenantId;
}