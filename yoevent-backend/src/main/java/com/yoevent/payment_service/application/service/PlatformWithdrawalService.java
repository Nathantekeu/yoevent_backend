package com.yoevent.payment_service.application.service;

import com.yoevent.payment_service.domain.model.PlatformWithdrawal;
import com.yoevent.payment_service.domain.port.in.PlatformWithdrawalUseCase;
import com.yoevent.payment_service.domain.port.out.PlatformWithdrawalRepositoryPort;
import com.yoevent.payment_service.domain.port.out.TicketingServicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PlatformWithdrawalService implements PlatformWithdrawalUseCase {

    private final PlatformWithdrawalRepositoryPort repository;
    private final TicketingServicePort ticketingServicePort;

    @Override
    public Map<String, BigDecimal> getPlatformRevenue() {
        BigDecimal collected = ticketingServicePort.getTotalPlatformFees();
        BigDecimal withdrawn = repository.sumWithdrawals();
        return Map.of(
                "totalCollected", collected,
                "totalWithdrawn", withdrawn,
                "availableBalance", collected.subtract(withdrawn)
        );
    }

    @Override
    public PlatformWithdrawal recordWithdrawal(BigDecimal amount, String note) {
        PlatformWithdrawal withdrawal = PlatformWithdrawal.builder()
                .amount(amount)
                .note(note)
                .recordedAt(LocalDateTime.now())
                .build();
        return repository.save(withdrawal);
    }

    @Override
    public List<PlatformWithdrawal> findAll() {
        return repository.findAll();
    }
}
