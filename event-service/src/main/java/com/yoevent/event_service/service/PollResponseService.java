package com.yoevent.event_service.service;

import com.yoevent.event_service.entity.PollResponse;
import com.yoevent.event_service.repository.PollResponseRepository;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PollResponseService {

    private final PollResponseRepository pollResponseRepository;

    public List<PollResponse> findAll() {
        return pollResponseRepository.findAll();
    }

    public Optional<PollResponse> findById(UUID id) {
        return pollResponseRepository.findById(id);
    }

    public PollResponse save(PollResponse pollResponse) {
        return pollResponseRepository.save(pollResponse);
    }

    public void deleteById(UUID id) {
        pollResponseRepository.deleteById(id);
    }
}
