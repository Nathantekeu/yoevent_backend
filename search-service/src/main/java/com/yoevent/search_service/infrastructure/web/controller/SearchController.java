package com.yoevent.search_service.infrastructure.web.controller;

import com.yoevent.search_service.domain.model.EventSearchResult;
import com.yoevent.search_service.domain.port.in.SearchUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchUseCase searchUseCase;

    /**
     * Search events. If X-Tenant-Id is provided, results are scoped to that tenant (premium use case).
     * Without a tenant header, all public events are searched (general discovery page).
     */
    @GetMapping
    public Flux<EventSearchResult> search(
            @RequestHeader(value = "X-Tenant-Id", required = false) String tenantId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean isPaid) {

        return searchUseCase.search(q, category, isPaid,
                (tenantId != null && !tenantId.isBlank()) ? tenantId : null);
    }

    @GetMapping("/suggest")
    public Flux<String> suggest(
            @RequestHeader(value = "X-Tenant-Id", required = false) String tenantId,
            @RequestParam String q) {

        if (q == null || q.isBlank()) {
            return Flux.empty();
        }
        return searchUseCase.suggest(q,
                (tenantId != null && !tenantId.isBlank()) ? tenantId : null);
    }
}
