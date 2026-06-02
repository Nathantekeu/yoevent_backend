package com.yoevent.payment_service.domain.port.in;

import com.yoevent.payment_service.infrastructure.web.dto.RefundRequest;
import com.yoevent.payment_service.infrastructure.web.dto.RefundResponse;
import com.yoevent.payment_service.infrastructure.persistence.entity.Payment;
import com.yoevent.payment_service.infrastructure.persistence.entity.Refund;
import com.yoevent.payment_service.infrastructure.web.mapper.RefundMapper;
import com.yoevent.payment_service.infrastructure.persistence.repository.RefundRepository;
import com.yoevent.payment_service.infrastructure.persistence.repository.PaymentRepository;
import com.yoevent.payment_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.payment_service.infrastructure.exception.BadRequestException;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): RefundUseCase.
 * Implemented by the application service RefundService.
 */
public interface RefundUseCase {

    List<RefundResponse> findAll();
    RefundResponse findById(UUID id);
    RefundResponse save(RefundRequest request);
    RefundResponse update(UUID id, RefundRequest request);
    void deleteById(UUID id);
}
