package com.yoevent.ticketing_service.infrastructure.persistence.repository;

import com.yoevent.ticketing_service.infrastructure.persistence.entity.TicketType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;


@Repository
public interface TicketTypeRepository extends JpaRepository<TicketType, UUID> {
}