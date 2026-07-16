package com.yoevent.event_service.application.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventRequest {
    @NotNull(message = "tenantId is required")
    private UUID tenantId;
    private UUID organizerId;
    private UUID eventTypeId;
    private UUID categoryId;
    @NotBlank(message = "title is required")
    private String title;
    private String description;
    private String format;
    private String status;
    private String visibility;
    private String coverImage;
    @Min(value = 1, message = "maxCapacity must be at least 1")
    private Integer maxCapacity;
    @Min(value = 0, message = "maxExhibitors must be zero or more")
    private Integer maxExhibitors;
    private Boolean isPaid;
    private String currency;
    private String themes;
    private String motto;
}
