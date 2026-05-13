package com.yoevent.event_service.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventLocationResponse {
    private UUID locationId;
    private UUID eventId;
    private String type;
    private String venueName;
    private String address;
    private String city;
    private String country;
    private Double latitude;
    private Double longitude;
    private String virtualPlatform;
    private String virtualLink;
}
