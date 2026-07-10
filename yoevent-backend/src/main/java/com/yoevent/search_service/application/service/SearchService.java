package com.yoevent.search_service.application.service;

import com.yoevent.search_service.domain.model.EventSearchResult;
import com.yoevent.search_service.domain.port.in.SearchUseCase;
import com.yoevent.search_service.domain.port.out.EventIndexPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
@RequiredArgsConstructor
public class SearchService implements SearchUseCase {

    private final EventIndexPort eventIndexPort;

    @Override
    public Flux<EventSearchResult> search(String q, String category, Boolean isPaid, String tenantId) {
        return eventIndexPort.search(q, category, isPaid, tenantId);
    }

    @Override
    public Flux<String> suggest(String q, String tenantId) {
        return eventIndexPort.suggestTitles(q, tenantId);
    }
}
