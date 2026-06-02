package com.yoevent.event_service.infrastructure.web.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;
import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NetworkingResponse {
    private UUID connectionId;
    private UUID eventId;
    private UUID userId1;
    private UUID userId2;
    private String status;
    private LocalDateTime connectedAt;
}