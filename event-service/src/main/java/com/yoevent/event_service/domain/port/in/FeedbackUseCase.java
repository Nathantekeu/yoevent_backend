package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.FeedbackRequest;
import com.yoevent.event_service.infrastructure.web.dto.FeedbackResponse;
import java.util.List;
import java.util.UUID;

public interface FeedbackUseCase {
    List<FeedbackResponse> findAll();
    FeedbackResponse findById(UUID id);
    FeedbackResponse save(FeedbackRequest request);
    FeedbackResponse update(UUID id, FeedbackRequest request);
    void deleteById(UUID id);
}
