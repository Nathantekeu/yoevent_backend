package com.yoevent.search_service.domain.port.in;

import com.yoevent.search_service.domain.model.EventSearchResult;
import reactor.core.publisher.Flux;

public interface SearchUseCase {
    Flux<EventSearchResult> search(String q, String category, Boolean isPaid, String tenantId);
    Flux<String> suggest(String q, String tenantId);
}
