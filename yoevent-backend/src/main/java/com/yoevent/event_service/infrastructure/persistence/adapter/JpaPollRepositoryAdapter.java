package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.Poll;
import com.yoevent.event_service.domain.port.out.PollRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.PollEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.PollRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaPollRepositoryAdapter implements PollRepositoryPort {

    private final PollRepository repository;

    @Override
    public Optional<Poll> findById(UUID id) {
        return repository.findById(id).map(PollEntityMapper::toDomain);
    }

    @Override
    public List<Poll> findAll() {
        return repository.findAll().stream().map(PollEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Poll save(Poll entity) {
        return PollEntityMapper.toDomain(repository.save(PollEntityMapper.toEntity(entity)));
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
