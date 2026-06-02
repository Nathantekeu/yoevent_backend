package com.yoevent.search_service.domain.port.out;

import com.yoevent.search_service.domain.model.EventSearchResult;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface EventIndexPort {
    Mono<Void> index(EventSearchResult result);
    Mono<Void> removeById(String id);
    Flux<EventSearchResult> search(String q, String category, Boolean isPaid, String tenantId);
    Flux<String> suggestTitles(String q, String tenantId);
}
