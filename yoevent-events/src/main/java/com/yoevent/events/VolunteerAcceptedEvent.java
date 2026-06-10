package com.yoevent.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VolunteerAcceptedEvent {
    private String connectionId;
    private String eventId;
    private String userId1;
    private String userId2;
    private String name;
    private String email;
    private String phone;
    private String role;
}
