package com.yoevent.event_service.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PollRequest {
    private UUID eventId;
    private UUID sessionId;
    @NotBlank(message = "question is required")
    private String question;
    @NotBlank(message = "options are required")
    private String options;
    private Boolean isActive;
    private UUID locationId;
}