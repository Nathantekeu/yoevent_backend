package com.yoevent.ticketing_service.domain.model;

import java.math.BigDecimal;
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
/** Domain model: TicketType. Pure POJO — no framework dependencies. */
public class TicketType {
    private UUID tenantId;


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

}