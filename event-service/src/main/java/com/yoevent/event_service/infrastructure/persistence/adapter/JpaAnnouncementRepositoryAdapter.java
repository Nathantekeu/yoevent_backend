package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.Announcement;
import com.yoevent.event_service.domain.port.out.AnnouncementRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.AnnouncementEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.AnnouncementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaAnnouncementRepositoryAdapter implements AnnouncementRepositoryPort {

    private final AnnouncementRepository repository;

    @Override
    public Optional<Announcement> findById(UUID id) {
        return repository.findById(id).map(AnnouncementEntityMapper::toDomain);
    }

    @Override
    public List<Announcement> findAll() {
        return repository.findAll().stream().map(AnnouncementEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Announcement save(Announcement entity) {
        return AnnouncementEntityMapper.toDomain(repository.save(AnnouncementEntityMapper.toEntity(entity)));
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
