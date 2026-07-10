package com.yoevent.ticketing_service.domain.model;

import java.math.BigDecimal;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
/** Domain model: OrderItem. Pure POJO — no framework dependencies. */
public class OrderItem {
    private UUID tenantId;


    private UUID itemId;

    private Order order;

    private TicketType ticketType;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal subtotal;

}