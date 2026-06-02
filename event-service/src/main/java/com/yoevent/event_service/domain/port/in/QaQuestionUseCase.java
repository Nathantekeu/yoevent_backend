package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.QaQuestionRequest;
import com.yoevent.event_service.infrastructure.web.dto.QaQuestionResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.QaQuestion;
import com.yoevent.event_service.infrastructure.web.mapper.QaQuestionMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.QaQuestionRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): QaQuestionUseCase.
 * Implemented by the application service QaQuestionService.
 */
public interface QaQuestionUseCase {

    List<QaQuestionResponse> findAll();
    QaQuestionResponse findById(UUID id);
    QaQuestionResponse save(QaQuestionRequest request);
    QaQuestionResponse update(UUID id, QaQuestionRequest request);
    void deleteById(UUID id);
}
