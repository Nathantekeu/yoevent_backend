package com.yoevent.payment_service.domain.port.out;

import java.math.BigDecimal;

public interface TicketingServicePort {

    BigDecimal getTotalPlatformFees();
}
