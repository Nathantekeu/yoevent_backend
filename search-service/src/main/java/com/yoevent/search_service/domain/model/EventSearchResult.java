package com.yoevent.search_service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Pure domain model — no framework annotations. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventSearchResult {
    private String id;
    private String tenantId;
    private String title;
    private String description;
    private String category;
    private Boolean isPaid;
}
