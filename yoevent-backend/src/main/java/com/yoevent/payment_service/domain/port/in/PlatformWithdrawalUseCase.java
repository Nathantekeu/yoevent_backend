package com.yoevent.payment_service.domain.port.in;

import com.yoevent.payment_service.domain.model.PlatformWithdrawal;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface PlatformWithdrawalUseCase {

    Map<String, BigDecimal> getPlatformRevenue();

    PlatformWithdrawal recordWithdrawal(BigDecimal amount, String note);

    List<PlatformWithdrawal> findAll();
}
