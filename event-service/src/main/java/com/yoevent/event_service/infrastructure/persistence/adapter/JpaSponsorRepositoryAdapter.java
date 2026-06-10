package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.Sponsor;
import com.yoevent.event_service.domain.port.out.SponsorRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.SponsorEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.SponsorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaSponsorRepositoryAdapter implements SponsorRepositoryPort {

    private final SponsorRepository repository;

    @Override
    public Optional<Sponsor> findById(UUID id) {
        return repository.findById(id).map(SponsorEntityMapper::toDomain);
    }

    @Override
    public List<Sponsor> findAll() {
        return repository.findAll().stream().map(SponsorEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Sponsor save(Sponsor entity) {
        return SponsorEntityMapper.toDomain(repository.save(SponsorEntityMapper.toEntity(entity)));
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
