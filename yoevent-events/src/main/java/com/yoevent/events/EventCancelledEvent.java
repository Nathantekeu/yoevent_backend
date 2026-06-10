package com.yoevent.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventCancelledEvent {
    private String eventId;
    private String tenantId;
    private Boolean isPaid;
    private String title;
}
