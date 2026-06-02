package com.yoevent.search_service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @deprecated Use {@link EventSearchResult} — the pure domain model.
 *             Kept for backward compatibility during migration; no framework annotations.
 */
@Deprecated
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventIndexDocument {
    private String id;
    private String tenantId;
    private String title;
    private String description;
    private String category;
    private Boolean isPaid;
}
