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
}