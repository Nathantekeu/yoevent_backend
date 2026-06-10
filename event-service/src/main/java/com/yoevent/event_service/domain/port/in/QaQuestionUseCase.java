package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.QaQuestionRequest;
import com.yoevent.event_service.infrastructure.web.dto.QaQuestionResponse;
import java.util.List;
import java.util.UUID;

public interface QaQuestionUseCase {
    List<QaQuestionResponse> findAll();
    QaQuestionResponse findById(UUID id);
    QaQuestionResponse save(QaQuestionRequest request);
    QaQuestionResponse update(UUID id, QaQuestionRequest request);
    void deleteById(UUID id);
}
