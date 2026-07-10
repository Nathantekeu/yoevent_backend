package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.SponsorshipPackage;
import com.yoevent.event_service.domain.port.out.SponsorshipPackageRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.SponsorshipPackageEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.SponsorshipPackageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaSponsorshipPackageRepositoryAdapter implements SponsorshipPackageRepositoryPort {

    private final SponsorshipPackageRepository repository;

    @Override
    public Optional<SponsorshipPackage> findById(UUID id) {
        return repository.findById(id).map(SponsorshipPackageEntityMapper::toDomain);
    }

    @Override
    public List<SponsorshipPackage> findAll() {
        return repository.findAll().stream().map(SponsorshipPackageEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public SponsorshipPackage save(SponsorshipPackage entity) {
        return SponsorshipPackageEntityMapper.toDomain(repository.save(SponsorshipPackageEntityMapper.toEntity(entity)));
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
