package com.yoevent.event_service.application.service;

import com.yoevent.event_service.domain.exception.DuplicateVoteException;
import com.yoevent.event_service.domain.port.in.PollResponseUseCase;
import com.yoevent.event_service.domain.port.out.PollResponseRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.entity.PollResponse;
import com.yoevent.event_service.infrastructure.persistence.mapper.PollResponseEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PollResponseService implements PollResponseUseCase {

    private final PollResponseRepositoryPort repository;

    @Override
    public List<PollResponse> findAll() {
        return repository.findAll().stream()
                .map(PollResponseEntityMapper::toEntity)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<PollResponse> findById(UUID id) {
        return repository.findById(id).map(PollResponseEntityMapper::toEntity);
    }

    @Override
    public PollResponse save(PollResponse pollResponse) {
        UUID pollId = pollResponse.getPoll() != null ? pollResponse.getPoll().getPollId() : null;
        UUID userId = pollResponse.getUserId();
        // Prevent a user from voting more than once on the same poll. A unique DB
        // constraint backs this check (uq_poll_response_user_poll) for race safety.
        if (pollId != null && userId != null && repository.existsByPollAndUser(pollId, userId)) {
            throw new DuplicateVoteException(
                    "User " + userId + " has already responded to poll " + pollId);
        }
        var domain = PollResponseEntityMapper.toDomain(pollResponse);
        return PollResponseEntityMapper.toEntity(repository.save(domain));
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }
}
