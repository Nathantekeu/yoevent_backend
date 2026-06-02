package com.yoevent.event_service.application.service;

import com.yoevent.event_service.infrastructure.web.dto.QaQuestionRequest;
import com.yoevent.event_service.infrastructure.web.dto.QaQuestionResponse;
import com.yoevent.event_service.infrastructure.persistence.entity.QaQuestion;
import com.yoevent.event_service.infrastructure.web.mapper.QaQuestionMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.QaQuestionRepository;
import com.yoevent.event_service.infrastructure.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
public class QaQuestionService {

    private final QaQuestionRepository repository;

    public List<QaQuestionResponse> findAll() {
        return repository.findAll().stream()
                .map(QaQuestionMapper::toDto)
                .collect(Collectors.toList());
    }

    public QaQuestionResponse findById(UUID id) {
        QaQuestion entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("QaQuestion not found with id: " + id));
        return QaQuestionMapper.toDto(entity);
    }

    public QaQuestionResponse save(QaQuestionRequest request) {
        QaQuestion entity = QaQuestionMapper.toEntity(request);
        QaQuestion saved_entity = repository.save(entity);
        return QaQuestionMapper.toDto(saved_entity);
    }

    public QaQuestionResponse update(UUID id, QaQuestionRequest request) {
        QaQuestion existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("QaQuestion not found with id: " + id));
        
        QaQuestion updated_entity = QaQuestionMapper.toEntity(request);
        updated_entity.setQuestionId(id);
        // keep old createdAt etc.
        
        return QaQuestionMapper.toDto(repository.save(updated_entity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("QaQuestion not found with id: " + id);
        }
        repository.deleteById(id);
    }
}