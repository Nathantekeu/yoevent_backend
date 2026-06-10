package com.yoevent.ticketing_service.infrastructure.web.controller;

import com.yoevent.ticketing_service.domain.port.in.OrderItemUseCase;
import com.yoevent.ticketing_service.infrastructure.web.dto.OrderItemRequest;
import com.yoevent.ticketing_service.infrastructure.web.dto.OrderItemResponse;
import com.yoevent.ticketing_service.infrastructure.web.mapper.OrderItemMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/orderitems")
@RequiredArgsConstructor
public class OrderItemController {

    private final OrderItemUseCase orderItemUseCase;

    @GetMapping
    public ResponseEntity<List<OrderItemResponse>> getAll() {
        return ResponseEntity.ok(orderItemUseCase.findAll().stream()
                .map(OrderItemMapper::toResponse)
                .collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderItemResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(OrderItemMapper.toResponse(orderItemUseCase.findById(id)));
    }

    @PostMapping
    public ResponseEntity<OrderItemResponse> create(@RequestBody OrderItemRequest request) {
        return new ResponseEntity<>(
                OrderItemMapper.toResponse(orderItemUseCase.save(OrderItemMapper.toDomain(request))),
                HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrderItemResponse> update(@PathVariable UUID id, @RequestBody OrderItemRequest request) {
        return ResponseEntity.ok(OrderItemMapper.toResponse(orderItemUseCase.update(id, OrderItemMapper.toDomain(request))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        orderItemUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
