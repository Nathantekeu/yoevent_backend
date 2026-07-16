package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.EventAnalytics;

public final class EventAnalyticsEntityMapper {

    private EventAnalyticsEntityMapper() {
    }

    public static EventAnalytics toDomain(com.yoevent.event_service.infrastructure.persistence.entity.EventAnalytics e) {
        if (e == null) return null;
        return EventAnalytics.builder()
                                .analyticsId(e.getAnalyticsId())
                .tenantId(e.getTenantId())
                .totalRegistrations(e.getTotalRegistrations())
                .totalCheckIns(e.getTotalCheckIns())
                .totalRevenue(e.getTotalRevenue())
                .pageViews(e.getPageViews())
                .registeredCount(e.getRegisteredCount())
                .averageRating(e.getAverageRating())
                .recordDate(e.getRecordDate())
                .event(e.getEvent() != null ? RelationRefs.eventDomain(e.getEvent().getEventId()) : null)
                .locationId(e.getLocationId())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.EventAnalytics toEntity(EventAnalytics d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.EventAnalytics.builder()
                                .analyticsId(d.getAnalyticsId())
                .tenantId(d.getTenantId())
                .totalRegistrations(d.getTotalRegistrations())
                .totalCheckIns(d.getTotalCheckIns())
                .totalRevenue(d.getTotalRevenue())
                .pageViews(d.getPageViews())
                .registeredCount(d.getRegisteredCount())
                .averageRating(d.getAverageRating())
                .recordDate(d.getRecordDate())
                .event(d.getEvent() != null ? RelationRefs.eventEntity(d.getEvent().getEventId()) : null)
                .locationId(d.getLocationId())
                .build();
    }
}
