package com.yoevent.event_service.mapper;

import com.yoevent.event_service.dto.EventCategoryRequest;
import com.yoevent.event_service.dto.EventCategoryResponse;
import com.yoevent.event_service.entity.EventCategory;

public class EventCategoryMapper {

    public static EventCategoryResponse toDto(EventCategory entity) {
        if (entity == null) return null;
        EventCategoryResponse dto = new EventCategoryResponse();
        dto.setCategoryId(entity.getCategoryId());
        dto.setTenantId(entity.getTenantId());
        dto.setName(entity.getName());
        dto.setIcon(entity.getIcon());
        return dto;
    }

    public static EventCategory toEntity(EventCategoryRequest request) {
        if (request == null) return null;
        EventCategory entity = new EventCategory();
        entity.setTenantId(request.getTenantId());
        entity.setName(request.getName());
        entity.setIcon(request.getIcon());
        return entity;
    }
}
