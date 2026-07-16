package com.yoevent.event_service.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
/** Domain model: Networking. Pure POJO — no framework dependencies. */
public class Networking {
    private UUID tenantId;


    private UUID connectionId;

    private Event event;

    private UUID userId1;

    private UUID userId2;

    private String status;

    private LocalDateTime connectedAt;

    private String name;

    private String email;

    private String phone;

    private String role;

    private String skills;

    private String availability;

    private String photoUrl;

    private UUID locationId;
}