package com.yoevent.ticketing_service.infrastructure.web.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketTypeResponse {
    private UUID ticketId;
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
    private UUID locationId;
    private UUID tenantId;
}