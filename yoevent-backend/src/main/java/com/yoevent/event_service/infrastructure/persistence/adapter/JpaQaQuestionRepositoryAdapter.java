package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.QaQuestion;
import com.yoevent.event_service.domain.port.out.QaQuestionRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.QaQuestionEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.QaQuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaQaQuestionRepositoryAdapter implements QaQuestionRepositoryPort {

    private final QaQuestionRepository repository;

    @Override
    public Optional<QaQuestion> findById(UUID id) {
        return repository.findById(id).map(QaQuestionEntityMapper::toDomain);
    }

    @Override
    public List<QaQuestion> findAll() {
        return repository.findAll().stream().map(QaQuestionEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public QaQuestion save(QaQuestion entity) {
        return QaQuestionEntityMapper.toDomain(repository.save(QaQuestionEntityMapper.toEntity(entity)));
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
