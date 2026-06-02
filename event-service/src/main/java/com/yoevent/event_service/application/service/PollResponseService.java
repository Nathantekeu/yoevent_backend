package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.persistence.entity.PollResponse;
import com.yoevent.event_service.infrastructure.persistence.repository.PollResponseRepository;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class PollResponseService {

    private final PollResponseRepository poll_response_repository;

    public List<PollResponse> findAll() {
        return poll_response_repository.findAll();
    }

    public Optional<PollResponse> findById(UUID id) {
        return poll_response_repository.findById(id);
    }

    public PollResponse save(PollResponse poll_response) {
        return poll_response_repository.save(poll_response);
    }

    public void deleteById(UUID id) {
        poll_response_repository.deleteById(id);
    }
}