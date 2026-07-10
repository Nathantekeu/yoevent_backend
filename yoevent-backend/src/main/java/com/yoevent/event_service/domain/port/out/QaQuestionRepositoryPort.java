package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.QaQuestion;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port (SPI) for QaQuestion persistence.
 * Implemented by the infrastructure adapter (QaQuestionRepositoryAdapter).
 */
public interface QaQuestionRepositoryPort {

    Optional<QaQuestion> findById(UUID id);

    List<QaQuestion> findAll();

    QaQuestion save(QaQuestion entity);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
