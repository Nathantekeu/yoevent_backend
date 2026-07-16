package com.yoevent.event_service.infrastructure.persistence.adapter;

import com.yoevent.event_service.domain.model.Person;
import com.yoevent.event_service.domain.port.out.PersonRepositoryPort;
import com.yoevent.event_service.infrastructure.persistence.mapper.PersonEntityMapper;
import com.yoevent.event_service.infrastructure.persistence.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component("eventJpaPersonRepositoryAdapter")
@RequiredArgsConstructor
public class JpaPersonRepositoryAdapter implements PersonRepositoryPort {

    private final PersonRepository repository;

    @Override
    public Optional<Person> findById(UUID id) {
        return repository.findById(id).map(PersonEntityMapper::toDomain);
    }

    @Override
    public Optional<Person> findByEmail(String email) {
        return repository.findByEmail(email).map(PersonEntityMapper::toDomain);
    }

    @Override
    public List<Person> findAll() {
        return repository.findAll().stream().map(PersonEntityMapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Person save(Person entity) {
        return PersonEntityMapper.toDomain(repository.save(PersonEntityMapper.toEntity(entity)));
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
