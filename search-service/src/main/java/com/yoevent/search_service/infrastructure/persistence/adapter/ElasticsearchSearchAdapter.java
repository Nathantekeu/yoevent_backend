package com.yoevent.search_service.infrastructure.persistence.adapter;

import com.yoevent.search_service.domain.model.EventSearchResult;
import com.yoevent.search_service.domain.port.out.EventIndexPort;
import com.yoevent.search_service.infrastructure.persistence.document.EventDocument;
import com.yoevent.search_service.infrastructure.persistence.repository.EventDocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.elasticsearch.core.ReactiveElasticsearchOperations;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ElasticsearchSearchAdapter implements EventIndexPort {

    private final EventDocumentRepository repository;
    private final ReactiveElasticsearchOperations operations;

    @Override
    public Mono<Void> index(EventSearchResult result) {
        return repository.save(toDocument(result)).then();
    }

    @Override
    public Mono<Void> removeById(String id) {
        return repository.deleteById(id);
    }

    @Override
    public Flux<EventSearchResult> search(String q, String category, Boolean isPaid, String tenantId) {
        List<Criteria> parts = new ArrayList<>();

        // Scope to a specific tenant (PREMIUM custom domain) or search all (public discovery)
        if (tenantId != null && !tenantId.isBlank()) {
            parts.add(new Criteria("tenantId").is(tenantId));
        }
        if (q != null && !q.isBlank()) {
            parts.add(new Criteria("title").contains(q).or(new Criteria("description").contains(q)));
        }
        if (category != null && !category.isBlank()) {
            parts.add(new Criteria("category").is(category));
        }
        if (isPaid != null) {
            parts.add(new Criteria("isPaid").is(isPaid));
        }

        if (parts.isEmpty()) {
            return repository.findAll().map(this::toDomain);
        }

        Criteria combined = parts.get(0);
        for (int i = 1; i < parts.size(); i++) {
            combined = combined.and(parts.get(i));
        }
        return operations.search(new CriteriaQuery(combined), EventDocument.class)
                .map(hit -> toDomain(hit.getContent()));
    }

    @Override
    public Flux<String> suggestTitles(String q, String tenantId) {
        Criteria criteria = tenantId != null && !tenantId.isBlank()
                ? new Criteria("tenantId").is(tenantId).and(new Criteria("title").fuzzy(q))
                : new Criteria("title").fuzzy(q);
        return operations.search(new CriteriaQuery(criteria), EventDocument.class)
                .map(hit -> hit.getContent().getTitle())
                .distinct();
    }

    private EventDocument toDocument(EventSearchResult r) {
        return EventDocument.builder()
                .id(r.getId())
                .tenantId(r.getTenantId())
                .title(r.getTitle())
                .description(r.getDescription())
                .category(r.getCategory())
                .isPaid(r.getIsPaid())
                .build();
    }

    private EventSearchResult toDomain(EventDocument doc) {
        return EventSearchResult.builder()
                .id(doc.getId())
                .tenantId(doc.getTenantId())
                .title(doc.getTitle())
                .description(doc.getDescription())
                .category(doc.getCategory())
                .isPaid(doc.getIsPaid())
                .build();
    }
}
