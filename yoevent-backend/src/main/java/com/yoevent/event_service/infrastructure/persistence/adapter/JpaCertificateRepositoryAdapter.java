package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.Certificate;
import com.yoevent.event_service.domain.port.out.CertificateRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.CertificateEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.CertificateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaCertificateRepositoryAdapter implements CertificateRepositoryPort {

    private final CertificateRepository repository;

    @Override
    public Optional<Certificate> findById(UUID id) {
        return repository.findById(id).map(CertificateEntityMapper::toDomain);
    }

    @Override
    public List<Certificate> findAll() {
        return repository.findAll().stream().map(CertificateEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Certificate> findByEventId(UUID eventId) {
        return repository.findByEventEventId(eventId).stream().map(CertificateEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Certificate> findByAttendeeId(UUID attendeeId) {
        return repository.findByAttendeeId(attendeeId).stream().map(CertificateEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Certificate save(Certificate entity) {
        return CertificateEntityMapper.toDomain(repository.save(CertificateEntityMapper.toEntity(entity)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }
}
