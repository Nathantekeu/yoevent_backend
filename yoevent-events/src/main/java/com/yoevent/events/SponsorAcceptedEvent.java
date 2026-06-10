package com.yoevent.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SponsorAcceptedEvent {
    private String sponsorId;
    private String eventId;
    private String companyName;
    private String contactName;
    private String name;
    private String email;
    private String phone;
    private String message;
}
