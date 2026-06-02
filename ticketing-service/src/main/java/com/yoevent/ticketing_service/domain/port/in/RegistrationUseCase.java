package com.yoevent.ticketing_service.domain.port.in;

import com.yoevent.ticketing_service.infrastructure.web.dto.RegistrationRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.RegistrationResponse;
import com.yoevent.ticketing_service.infrastructure.persistence.entity.Registration;
import com.yoevent.ticketing_service.infrastructure.web.mapper.RegistrationMapper;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.RegistrationRepository;
import com.yoevent.ticketing_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): RegistrationUseCase.
 * Implemented by the application service RegistrationService.
 */
public interface RegistrationUseCase {

    List<RegistrationResponse> findAll();
    RegistrationResponse findById(UUID id);
    RegistrationResponse save(RegistrationRequest request);
    RegistrationResponse update(UUID id, RegistrationRequest request);
    void deleteById(UUID id);
}
