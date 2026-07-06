package com.yoevent.payment_service.application.service;

import com.yoevent.payment_service.domain.model.Payment;
import com.yoevent.payment_service.domain.model.Refund;
import com.yoevent.payment_service.domain.model.TenantWithdrawal;
import com.yoevent.payment_service.domain.port.in.TenantWithdrawalUseCase;
import com.yoevent.payment_service.domain.port.out.AuthServicePort;
import com.yoevent.payment_service.domain.port.out.PaymentRepositoryPort;
import com.yoevent.payment_service.domain.port.out.RefundRepositoryPort;
import com.yoevent.payment_service.domain.port.out.TenantWithdrawalRepositoryPort;
import com.yoevent.payment_service.infrastructure.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TenantWithdrawalService implements TenantWithdrawalUseCase {

    private final TenantWithdrawalRepositoryPort repository;
    private final PaymentRepositoryPort paymentRepository;
    private final RefundRepositoryPort refundRepository;
    private final CampayService campayService;
    private final AuthServicePort authServicePort;

    @Value("${stripe.api.key:}")
    private String stripeApiKey;

    @Override
    public List<TenantWithdrawal> getWithdrawalsByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId);
    }

    @Override
    public BigDecimal getAvailableBalance(UUID tenantId) {
        List<Payment> payments = paymentRepository.findByTenantIdAndStatusIn(
                tenantId, List.of("SUCCESSFUL", "REFUNDED"));
        BigDecimal totalPayments = payments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<TenantWithdrawal> withdrawals = repository.findByTenantIdAndStatus(tenantId, "SUCCESSFUL");
        BigDecimal totalWithdrawals = withdrawals.stream()
                .map(TenantWithdrawal::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Refund> refunds = refundRepository.findByTenantIdAndStatus(tenantId, "SUCCESSFUL");
        BigDecimal totalRefunds = refunds.stream()
                .map(Refund::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal balance = totalPayments.subtract(totalWithdrawals).subtract(totalRefunds);
        return balance.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : balance;
    }

    @Override
    public TenantWithdrawal withdraw(UUID tenantId, BigDecimal amount, String currency, String provider) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Withdrawal amount must be greater than zero");
        }

        BigDecimal available = getAvailableBalance(tenantId);
        if (amount.compareTo(available) > 0) {
            throw new BadRequestException("Insufficient balance. Available balance is: " + available);
        }

        if (provider == null || provider.trim().isEmpty()) {
            throw new BadRequestException("Withdrawal provider (momo or stripe) must be specified");
        }

        String resolvedCurrency = currency != null ? currency : "XAF";

        TenantWithdrawal withdrawal = TenantWithdrawal.builder()
                .tenantId(tenantId)
                .amount(amount)
                .currency(resolvedCurrency)
                .provider(provider)
                .status("PENDING")
                .createdAt(LocalDateTime.now())
                .build();

        withdrawal = repository.save(withdrawal);

        if ("momo".equalsIgnoreCase(provider)) {
            processMomoWithdrawal(tenantId, withdrawal, amount, resolvedCurrency);
        } else if ("stripe".equalsIgnoreCase(provider)) {
            processStripeWithdrawal(tenantId, withdrawal, amount, resolvedCurrency);
        } else {
            withdrawal.setStatus("FAILED");
            repository.save(withdrawal);
            throw new BadRequestException("Unsupported payout provider: " + provider);
        }

        return repository.save(withdrawal);
    }

    private void processMomoWithdrawal(UUID tenantId, TenantWithdrawal withdrawal,
                                       BigDecimal amount, String currency) {
        Map<String, Object> settings = authServicePort.getTenantSettings(tenantId)
                .orElseThrow(() -> {
                    withdrawal.setStatus("FAILED");
                    repository.save(withdrawal);
                    return new BadRequestException("Payout settings not configured. Please set up MoMo details first.");
                });

        Object phoneObj = settings.get("payoutMomoNumber");
        if (phoneObj == null || phoneObj.toString().trim().isEmpty()) {
            withdrawal.setStatus("FAILED");
            repository.save(withdrawal);
            throw new BadRequestException("MoMo number not set in payout settings.");
        }

        try {
            Map<String, Object> campayRes = campayService.withdraw(
                    phoneObj.toString(), amount, currency,
                    withdrawal.getWithdrawalId().toString(),
                    "Organizer withdrawal request for tenant ID: " + tenantId);
            Object ref = campayRes.get("reference");
            if (ref != null) {
                withdrawal.setProviderReference(ref.toString());
            }
            withdrawal.setStatus("SUCCESSFUL");
        } catch (Exception e) {
            log.error("Campay withdrawal error for tenant {}", tenantId, e);
            withdrawal.setStatus("FAILED");
            repository.save(withdrawal);
            throw new BadRequestException("Mobile money withdrawal transaction failed: " + e.getMessage());
        }
    }

    private void processStripeWithdrawal(UUID tenantId, TenantWithdrawal withdrawal,
                                           BigDecimal amount, String currency) {
        String connectedAccountId = authServicePort.getTenant(tenantId)
                .filter(t -> t.stripeAccountId() != null && !t.stripeAccountId().isBlank())
                .filter(AuthServicePort.TenantInfo::stripeOnboardingComplete)
                .map(AuthServicePort.TenantInfo::stripeAccountId)
                .orElse(null);

        if (connectedAccountId == null) {
            withdrawal.setStatus("FAILED");
            repository.save(withdrawal);
            throw new BadRequestException("Stripe Connected Account is not onboarded or onboarding not completed.");
        }

        boolean isMockStripe = stripeApiKey == null
                || stripeApiKey.trim().isEmpty()
                || "mock_key".equalsIgnoreCase(stripeApiKey);

        if (isMockStripe) {
            withdrawal.setProviderReference("mock_po_" + UUID.randomUUID().toString().substring(0, 8));
            withdrawal.setStatus("SUCCESSFUL");
            return;
        }

        try {
            com.stripe.Stripe.apiKey = stripeApiKey;
            long cents = amount.multiply(new BigDecimal(100)).longValue();

            com.stripe.param.PayoutCreateParams params = com.stripe.param.PayoutCreateParams.builder()
                    .setAmount(cents)
                    .setCurrency(currency.toLowerCase())
                    .build();

            com.stripe.model.Payout payout = com.stripe.model.Payout.create(params,
                    com.stripe.net.RequestOptions.builder()
                            .setStripeAccount(connectedAccountId)
                            .build());

            withdrawal.setProviderReference(payout.getId());
            withdrawal.setStatus("SUCCESSFUL");
        } catch (Exception e) {
            log.error("Stripe payout creation failed for tenant {}", tenantId, e);
            withdrawal.setStatus("FAILED");
            repository.save(withdrawal);
            throw new BadRequestException("Stripe payout error: " + e.getMessage());
        }
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }
}
