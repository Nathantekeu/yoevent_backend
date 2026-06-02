package com.yoevent.ticketing_service.application.service;

import com.yoevent.ticketing_service.infrastructure.persistence.entity.TicketType;
import com.yoevent.ticketing_service.infrastructure.persistence.repository.TicketTypeRepository;
import com.yoevent.ticketing_service.infrastructure.exception.ResourceNotFoundException;
import com.yoevent.ticketing_service.infrastructure.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.UUID;

/**
 * Service to manage ticket capacities using Redis atomic operations.
 * Prevents concurrent overselling of event tickets.
 *
 * @author Thomas Djotio Ndié
 * @since 2026-05-27
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TicketCapacityService {

    private final StringRedisTemplate redisTemplate;
    private final TicketTypeRepository ticketTypeRepository;

    private static final String CAPACITY_KEY_PREFIX = "ticket:capacity:";

    private static final String RESERVATION_LUA_SCRIPT =
            "local key = KEYS[1]\n" +
            "local requested = tonumber(ARGV[1])\n" +
            "local initial_capacity = tonumber(ARGV[2])\n" +
            "\n" +
            "local current = redis.call('get', key)\n" +
            "if not current then\n" +
            "    redis.call('setex', key, 86400, initial_capacity)\n" +
            "    current = initial_capacity\n" +
            "else\n" +
            "    current = tonumber(current)\n" +
            "end\n" +
            "\n" +
            "if current >= requested then\n" +
            "    redis.call('decrby', key, requested)\n" +
            "    return 1\n" +
            "else\n" +
            "    return 0\n" +
            "end";

    /**
     * Atomically check and reserve ticket capacity in Redis.
     *
     * @param ticketTypeId ID of the ticket type
     * @param quantity number of tickets to reserve
     * @throws ResourceNotFoundException if ticket type does not exist
     * @throws BadRequestException if sale has not started, has ended, or capacity is insufficient
     */
    public void reserveCapacity(UUID ticketTypeId, int quantity) {
        if (quantity <= 0) {
            throw new BadRequestException("Quantity must be greater than zero");
        }

        TicketType ticketType = ticketTypeRepository.findById(ticketTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("TicketType not found with id: " + ticketTypeId));

        // Validate ticket sale dates
        LocalDateTime now = LocalDateTime.now();
        if (ticketType.getSaleStart() != null && now.isBefore(ticketType.getSaleStart())) {
            throw new BadRequestException("Ticket sales have not started yet");
        }
        if (ticketType.getSaleEnd() != null && now.isAfter(ticketType.getSaleEnd())) {
            throw new BadRequestException("Ticket sales have ended");
        }

        int dbAvailable = (ticketType.getQuantityAvailable() != null ? ticketType.getQuantityAvailable() : 0)
                - (ticketType.getQuantitySold() != null ? ticketType.getQuantitySold() : 0);

        String key = CAPACITY_KEY_PREFIX + ticketTypeId;

        DefaultRedisScript<Long> script = new DefaultRedisScript<>(RESERVATION_LUA_SCRIPT, Long.class);
        Long result = redisTemplate.execute(
                script,
                Collections.singletonList(key),
                String.valueOf(quantity),
                String.valueOf(dbAvailable)
        );

        if (result == null || result == 0) {
            log.warn("Ticket type {} is sold out or has insufficient capacity for quantity {}", ticketTypeId, quantity);
            throw new BadRequestException("Insufficient ticket capacity available");
        }

        log.info("Successfully reserved {} tickets for type {} in Redis", quantity, ticketTypeId);
    }

    /**
     * Release previously reserved capacity in Redis (e.g. if purchase fails or is cancelled).
     *
     * @param ticketTypeId ID of the ticket type
     * @param quantity number of tickets to release
     */
    public void releaseCapacity(UUID ticketTypeId, int quantity) {
        if (quantity <= 0) return;

        String key = CAPACITY_KEY_PREFIX + ticketTypeId;
        Boolean exists = redisTemplate.hasKey(key);

        if (Boolean.TRUE.equals(exists)) {
            redisTemplate.opsForValue().increment(key, quantity);
            log.info("Released {} tickets for type {} in Redis", quantity, ticketTypeId);
        }
    }

    /**
     * Invalidate cached capacity in Redis (e.g. when ticket type capacity is updated).
     *
     * @param ticketTypeId ID of the ticket type
     */
    public void invalidateCache(UUID ticketTypeId) {
        String key = CAPACITY_KEY_PREFIX + ticketTypeId;
        redisTemplate.delete(key);
        log.info("Invalidated Redis capacity cache for ticket type {}", ticketTypeId);
    }
}
