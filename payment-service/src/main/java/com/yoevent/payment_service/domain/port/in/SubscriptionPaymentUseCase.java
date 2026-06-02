package com.yoevent.payment_service.domain.port.in;

import com.yoevent.payment_service.infrastructure.web.dto.SubscriptionPaymentRequest;
import com.yoevent.payment_service.infrastructure.web.dto.SubscriptionPaymentResponse;
import com.yoevent.payment_service.infrastructure.persistence.entity.SubscriptionPayment;
import com.yoevent.payment_service.infrastructure.web.mapper.SubscriptionPaymentMapper;
import com.yoevent.payment_service.infrastructure.persistence.repository.SubscriptionPaymentRepository;
import com.yoevent.payment_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.payment_service.infrastructure.exception.BadRequestException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): SubscriptionPaymentUseCase.
 * Implemented by the application service SubscriptionPaymentService.
 */
public interface SubscriptionPaymentUseCase {

    List<SubscriptionPaymentResponse> findByTenantId(UUID tenantId);
    SubscriptionPaymentResponse subscribe(SubscriptionPaymentRequest request);
    SubscriptionPaymentResponse findById(UUID id);
}
