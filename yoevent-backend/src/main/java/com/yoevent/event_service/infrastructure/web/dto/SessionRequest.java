package com.yoevent.event_service.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class SessionRequest {
    @NotNull(message = "eventId is required")
    private UUID eventId;
    private UUID trackId;
    @NotBlank(message = "title is required")
    private String title;
    private String description;
    private String type;
    @NotNull(message = "startTime is required")
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer maxCapacity;
    private Boolean isRecorded;
    private String recordingUrl;
    private UUID locationId;
}