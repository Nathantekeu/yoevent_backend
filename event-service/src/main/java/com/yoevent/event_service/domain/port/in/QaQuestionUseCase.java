package com.yoevent.event_service.domain.port.in;

import com.yoevent.event_service.infrastructure.web.dto.QaQuestionRequest;
import com.yoevent.event_service.infrastructure.web.dto.QaQuestionResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface QaQuestionUseCase {
    List<QaQuestionResponse> findAll();
    Page<QaQuestionResponse> findAll(Pageable pageable);
    QaQuestionResponse findById(UUID id);
    QaQuestionResponse save(QaQuestionRequest request);
    QaQuestionResponse update(UUID id, QaQuestionRequest request);
    void deleteById(UUID id);
}
