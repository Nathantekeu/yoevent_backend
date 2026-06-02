package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.FeedbackRequest;
import com.yoevent.event_service.infrastructure.web.dto.FeedbackResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.Feedback;
import com.yoevent.event_service.infrastructure.web.mapper.FeedbackMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.FeedbackRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): FeedbackUseCase.
 * Implemented by the application service FeedbackService.
 */
public interface FeedbackUseCase {

    List<FeedbackResponse> findAll();
    FeedbackResponse findById(UUID id);
    FeedbackResponse save(FeedbackRequest request);
    FeedbackResponse update(UUID id, FeedbackRequest request);
    void deleteById(UUID id);
}
