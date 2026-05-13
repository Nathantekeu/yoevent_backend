package com.yoevent.payment_service.service;

import com.yoevent.payment_service.dto.RefundRequest;
import com.yoevent.payment_service.dto.RefundResponse;
import com.yoevent.payment_service.entity.Refund;
import com.yoevent.payment_service.mapper.RefundMapper;
import com.yoevent.payment_service.repository.RefundRepository;
import com.yoevent.payment_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RefundService {

    private final RefundRepository repository;

    public List<RefundResponse> findAll() {
        return repository.findAll().stream()
                .map(RefundMapper::toDto)
                .collect(Collectors.toList());
    }

    public RefundResponse findById(UUID id) {
        Refund entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Refund not found with id: " + id));
        return RefundMapper.toDto(entity);
    }

    public RefundResponse save(RefundRequest request) {
        Refund entity = RefundMapper.toEntity(request);
        Refund savedEntity = repository.save(entity);
        return RefundMapper.toDto(savedEntity);
    }

    public RefundResponse update(UUID id, RefundRequest request) {
        Refund existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Refund not found with id: " + id));
        
        Refund updatedEntity = RefundMapper.toEntity(request);
        updatedEntity.setRefundId(id);
        // keep old created_at etc.
        
        return RefundMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Refund not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
