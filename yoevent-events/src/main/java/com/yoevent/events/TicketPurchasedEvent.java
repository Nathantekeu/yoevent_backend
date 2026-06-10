package com.yoevent.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketPurchasedEvent {
    private String eventId;
    private String orderId;
    private BigDecimal totalAmount;
}
