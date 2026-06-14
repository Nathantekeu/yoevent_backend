package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.PollResponse;
import com.yoevent.event_service.domain.port.out.PollResponseRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.PollResponseEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.PollResponseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaPollResponseRepositoryAdapter implements PollResponseRepositoryPort {

    private final PollResponseRepository repository;

    @Override
    public Optional<PollResponse> findById(UUID id) {
        return repository.findById(id).map(PollResponseEntityMapper::toDomain);
    }

    @Override
    public List<PollResponse> findAll() {
        return repository.findAll().stream().map(PollResponseEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public PollResponse save(PollResponse entity) {
        return PollResponseEntityMapper.toDomain(repository.save(PollResponseEntityMapper.toEntity(entity)));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    @Override
    public boolean existsByPollAndUser(UUID pollId, UUID userId) {
        return repository.existsByPoll_PollIdAndUserId(pollId, userId);
    }
}
