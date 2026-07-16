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
public class SessionSpeakerResponse {
    private UUID id;
    private UUID sessionId;
    private UUID speakerId;
    private String role;
    private String imageUrl;
    private UUID eventId;
    private String name;
    private String bio;
    private String company;
    private String title;
    private String photoUrl;
    private UUID locationId;
    private UUID tenantId;
}