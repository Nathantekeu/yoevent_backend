package com.yoevent.event_service.mapper;

import com.yoevent.event_service.dto.EventAnalyticsRequest;
import com.yoevent.event_service.dto.EventAnalyticsResponse;
import com.yoevent.event_service.entity.EventAnalytics;

public class EventAnalyticsMapper {

    public static EventAnalyticsResponse toDto(EventAnalytics entity) {
        if (entity == null) return null;
        EventAnalyticsResponse dto = new EventAnalyticsResponse();
        dto.setAnalyticsId(entity.getAnalyticsId());
        dto.setEventId(entity.getEvent() != null ? entity.getEvent().getEventId() : null);
        dto.setTotalRegistrations(entity.getTotalRegistrations());
        dto.setTotalCheckIns(entity.getTotalCheckIns());
        dto.setTotalRevenue(entity.getTotalRevenue());
        dto.setPageViews(entity.getPageViews());
        dto.setRecordDate(entity.getRecordDate());
        return dto;
    }

    public static EventAnalytics toEntity(EventAnalyticsRequest request) {
        if (request == null) return null;
        EventAnalytics entity = new EventAnalytics();
        if (request.getEventId() != null) {
            com.yoevent.event_service.entity.Event related = new com.yoevent.event_service.entity.Event();
            related.setEventId(request.getEventId());
            entity.setEvent(related);
        }
        entity.setTotalRegistrations(request.getTotalRegistrations());
        entity.setTotalCheckIns(request.getTotalCheckIns());
        entity.setTotalRevenue(request.getTotalRevenue());
        entity.setPageViews(request.getPageViews());
        entity.setRecordDate(request.getRecordDate());
        return entity;
    }
}
