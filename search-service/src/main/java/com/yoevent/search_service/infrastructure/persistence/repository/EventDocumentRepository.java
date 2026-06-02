package com.yoevent.search_service.infrastructure.persistence.repository;

import com.yoevent.search_service.infrastructure.persistence.document.EventDocument;
import org.springframework.data.elasticsearch.repository.ReactiveElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EventDocumentRepository extends ReactiveElasticsearchRepository<EventDocument, String> {
}
