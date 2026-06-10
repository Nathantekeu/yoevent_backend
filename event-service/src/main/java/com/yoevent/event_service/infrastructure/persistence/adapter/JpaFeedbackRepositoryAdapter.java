package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.Feedback;
import com.yoevent.event_service.domain.port.out.FeedbackRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.FeedbackEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.FeedbackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaFeedbackRepositoryAdapter implements FeedbackRepositoryPort {

    private final FeedbackRepository repository;

    @Override
    public Optional<Feedback> findById(UUID id) {
        return repository.findById(id).map(FeedbackEntityMapper::toDomain);
    }

    @Override
    public List<Feedback> findAll() {
        return repository.findAll().stream().map(FeedbackEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Feedback save(Feedback entity) {
        return FeedbackEntityMapper.toDomain(repository.save(FeedbackEntityMapper.toEntity(entity)));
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
