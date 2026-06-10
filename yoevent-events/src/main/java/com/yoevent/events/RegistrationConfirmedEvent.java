package com.yoevent.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationConfirmedEvent {
    private String registrationId;
    private String eventId;
    private String userId;
    private String tenantId;
    private String email;
    private String confirmationCode;
    private String ticketName;
    private double price;
}
