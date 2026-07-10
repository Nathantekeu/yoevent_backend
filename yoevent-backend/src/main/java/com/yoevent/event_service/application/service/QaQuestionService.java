package com.yoevent.event_service.application.service;

import com.yoevent.common.tenant.TenantGuard;

import com.yoevent.common.tenant.TenantContext;
import com.yoevent.event_service.domain.port.in.QaQuestionUseCase;
import com.yoevent.event_service.domain.port.out.QaQuestionRepositoryPort;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.event_service.infrastructure.persistence.mapper.QaQuestionEntityMapper;
import com.yoevent.event_service.infrastructure.web.dto.QaQuestionRequest;
import com.yoevent.event_service.infrastructure.web.dto.QaQuestionResponse;
import com.yoevent.event_service.infrastructure.web.mapper.QaQuestionMapper;
import lombok.RequiredArgsConstructor;
import com.yoevent.event_service.application.util.PageUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QaQuestionService implements QaQuestionUseCase {

    private final QaQuestionRepositoryPort repository;

    @Override
    public List<QaQuestionResponse> findAll() {
        return repository.findAll().stream()
                .map(d -> QaQuestionMapper.toDto(QaQuestionEntityMapper.toEntity(d)))
                .collect(Collectors.toList());
    }

    @Override
    public Page<QaQuestionResponse> findAll(Pageable pageable) {
        return PageUtil.paginate(findAll(), pageable);
    }

    @Override
    public QaQuestionResponse findById(UUID id) {
        return repository.findById(id)
                .map(d -> QaQuestionMapper.toDto(QaQuestionEntityMapper.toEntity(d)))
                .orElseThrow(() -> new ResourceNotFoundException("QaQuestion not found with id: " + id));
    }

    @Override
    public QaQuestionResponse save(QaQuestionRequest request) {
        var domain = QaQuestionEntityMapper.toDomain(QaQuestionMapper.toEntity(request));
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) domain.setTenantId(java.util.UUID.fromString(tid));
        var saved = repository.save(domain);
        return QaQuestionMapper.toDto(QaQuestionEntityMapper.toEntity(saved));
    }

    @Override
    public QaQuestionResponse update(UUID id, QaQuestionRequest request) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("QaQuestion not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        var domain = QaQuestionEntityMapper.toDomain(QaQuestionMapper.toEntity(request));
        domain.setQuestionId(id);
        String tid = TenantContext.getTenantId();
        if (tid != null && !tid.isBlank()) domain.setTenantId(java.util.UUID.fromString(tid));
        return QaQuestionMapper.toDto(QaQuestionEntityMapper.toEntity(repository.save(domain)));
    }

    @Override
    public void deleteById(UUID id) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("QaQuestion not found with id: " + id));
        TenantGuard.requireTenantAccess(existing.getTenantId());
        repository.deleteById(id);
    }
}
