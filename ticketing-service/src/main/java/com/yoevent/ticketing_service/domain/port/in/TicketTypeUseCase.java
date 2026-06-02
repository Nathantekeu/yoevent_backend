package com.yoevent.ticketing_service.domain.port.in;

import com.yoevent.ticketing_service.infrastructure.web.dto.TicketTypeRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.TicketTypeResponse;
import com.yoevent.ticketing_service.infrastructure.persistence.entity.TicketType;
import com.yoevent.ticketing_service.infrastructure.web.mapper.TicketTypeMapper;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.TicketTypeRepository;
import com.yoevent.ticketing_service.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Input port (use case): TicketTypeUseCase.
 * Implemented by the application service TicketTypeService.
 */
public interface TicketTypeUseCase {

    List<TicketTypeResponse> findAll();
    TicketTypeResponse findById(UUID id);
    TicketTypeResponse save(TicketTypeRequest request);
    TicketTypeResponse update(UUID id, TicketTypeRequest request);
    void deleteById(UUID id);
}
