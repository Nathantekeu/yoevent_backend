package com.yoevent.event_service.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;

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
}
