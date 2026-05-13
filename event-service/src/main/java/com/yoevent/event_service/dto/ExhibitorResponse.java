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
public class ExhibitorResponse {
    private UUID exhibitorId;
    private UUID eventId;
    private UUID userId;
    private String companyName;
    private String logo;
    private String boothNumber;
    private String website;
    private String status;
}
