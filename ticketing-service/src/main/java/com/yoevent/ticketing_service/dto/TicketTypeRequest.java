package com.yoevent.ticketing_service.dto;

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
public class TicketTypeRequest {
    private UUID eventId;
    private String name;
    private String description;
    private BigDecimal price;
    private String currency;
    private Integer quantityAvailable;
    private Integer quantitySold;
    private LocalDateTime saleStart;
    private LocalDateTime saleEnd;
    private Integer maxPerOrder;
}
