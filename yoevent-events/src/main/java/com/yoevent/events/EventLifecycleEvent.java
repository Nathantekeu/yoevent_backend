package com.yoevent.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventLifecycleEvent {
    private String action;
    private String eventId;
    private String tenantId;
    private String title;
    private String description;
    private Boolean isPaid;
    private String category;
}
