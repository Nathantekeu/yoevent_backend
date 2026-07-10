package com.yoevent.ticketing_service.domain.port.out;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface PaymentServicePort {

    List<PaymentInfo> findSuccessfulPaymentsByOrderId(UUID orderId);

    void createRefund(UUID paymentId, BigDecimal amount, String reason);

    record PaymentInfo(UUID paymentId, BigDecimal amount, String status) {}
}
