package com.yoevent.event_service.domain.port.out;

import com.yoevent.event_service.domain.model.Person;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PersonRepositoryPort {
    Optional<Person> findById(UUID id);
    Optional<Person> findByEmail(String email);
    List<Person> findAll();
    Person save(Person entity);
    void deleteById(UUID id);
    boolean existsById(UUID id);
}
