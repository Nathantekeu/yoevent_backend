package com.yoevent.events;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendeeNotificationEvent {
    private String eventId;
    private String tenantId;
    @JsonAlias("eventTitle")
    private String title;
    private Boolean isPaid;
    private List<String> userIds;
    private String message;
    private String type;
}
