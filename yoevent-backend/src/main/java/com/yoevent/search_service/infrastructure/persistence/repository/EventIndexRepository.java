package com.yoevent.search_service.infrastructure.persistence.repository;

import com.yoevent.search_service.infrastructure.persistence.document.EventDocument;
import org.springframework.data.elasticsearch.repository.ReactiveElasticsearchRepository;
import org.springframework.stereotype.Repository;

/**
 * @deprecated Prefer {@link EventDocumentRepository} which uses the infrastructure-layer document.
 *             Retained to avoid breaking any existing wiring until full cleanup.
 */
@Deprecated
@Repository
public interface EventIndexRepository extends ReactiveElasticsearchRepository<EventDocument, String> {
}
