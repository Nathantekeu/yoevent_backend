package com.yoevent.event_service.domain.port.out;

public interface OutboxRepositoryPort {
    void enqueueEvent(String topic, String key, String payload);
}
