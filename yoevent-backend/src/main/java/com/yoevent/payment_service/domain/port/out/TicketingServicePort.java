package com.yoevent.payment_service.domain.port.out;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface TicketingServicePort {

    BigDecimal getTotalPlatformFees();

    Optional<UUID> getOrderOwnerId(UUID orderId);
}
