package com.yoevent.event_service.service;

import com.yoevent.event_service.dto.QaQuestionRequest;
import com.yoevent.event_service.dto.QaQuestionResponse;
import com.yoevent.event_service.entity.QaQuestion;
import com.yoevent.event_service.mapper.QaQuestionMapper;
import com.yoevent.event_service.repository.QaQuestionRepository;
import com.yoevent.event_service.exception.ResourceNotFoundException;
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
        QaQuestion savedEntity = repository.save(entity);
        return QaQuestionMapper.toDto(savedEntity);
    }

    public QaQuestionResponse update(UUID id, QaQuestionRequest request) {
        QaQuestion existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("QaQuestion not found with id: " + id));
        
        QaQuestion updatedEntity = QaQuestionMapper.toEntity(request);
        updatedEntity.setQuestionId(id);
        // keep old created_at etc.
        
        return QaQuestionMapper.toDto(repository.save(updatedEntity));
    }

    public void deleteById(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("QaQuestion not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
