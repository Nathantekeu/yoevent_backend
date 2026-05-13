package com.yoevent.payment_service.service;

import com.yoevent.payment_service.dto.PaymentRequest;
import com.yoevent.payment_service.dto.PaymentResponse;
import com.yoevent.payment_service.entity.Payment;
import com.yoevent.payment_service.mapper.PaymentMapper;
import com.yoevent.payment_service.repository.PaymentRepository;
import com.yoevent.payment_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository repository;

    public List<PaymentResponse> findAll() {
        return repository.findAll().stream()
                .map(PaymentMapper::toDto)
                .collect(Collectors.toList());
    }

    public PaymentResponse findById(UUID id) {
        Payment entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
        return PaymentMapper.toDto(entity);
    }

    public PaymentResponse save(PaymentRequest request) {
        Payment entity = PaymentMapper.toEntity(request);
        Payment savedEntity = repository.save(entity);
        return PaymentMapper.toDto(savedEntity);
    }

    public PaymentResponse update(UUID id, PaymentRequest request) {
        Payment existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
        
        Payment updatedEntity = PaymentMapper.toEntity(request);
        updatedEntity.setPaymentId(id);
        // keep old created_at etc.
        
        return PaymentMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Payment not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
