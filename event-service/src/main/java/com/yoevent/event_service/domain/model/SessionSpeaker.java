package com.yoevent.event_service.domain.model;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
/** Domain model: SessionSpeaker. Pure POJO — no framework dependencies. */
public class SessionSpeaker {
    private UUID tenantId;


    private UUID id;

    private Session session;

    private UUID speakerId;

    private String role;

    private String imageUrl;

}