package com.yoevent.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantPlanChangedEvent {
    private String tenantId;
    private String planId;
    private String planName;
    private Integer maxEvents;
    private Integer maxUsers;
    private Integer maxAttendeesPerEvent;
}
