package com.yoevent.payment_service.domain.port.in;

import com.yoevent.payment_service.infrastructure.web.dto.PaymentRequest;
import com.yoevent.payment_service.infrastructure.web.dto.PaymentResponse;
import com.yoevent.payment_service.infrastructure.persistence.entity.Payment;
import com.yoevent.payment_service.infrastructure.web.mapper.PaymentMapper;
import com.yoevent.payment_service.infrastructure.persistence.repository.PaymentRepository;
import com.yoevent.payment_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.payment_service.infrastructure.exception.BadRequestException;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): PaymentUseCase.
 * Implemented by the application service PaymentService.
 */
public interface PaymentUseCase {

    List<PaymentResponse> findAll();
    List<PaymentResponse> findByTenantId(UUID tenantId);
    PaymentResponse findById(UUID id);
    PaymentResponse save(PaymentRequest request);
    PaymentResponse update(UUID id, PaymentRequest request);
    void deleteById(UUID id);
}
