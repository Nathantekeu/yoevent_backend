package com.yoevent.auth_service.mapper;

import com.yoevent.auth_service.dto.PlatformRequest;
import com.yoevent.auth_service.dto.PlatformResponse;
import com.yoevent.auth_service.entity.Platform;

public class PlatformMapper {

    public static PlatformResponse toDto(Platform entity) {
        if (entity == null) return null;
        PlatformResponse dto = new PlatformResponse();
        dto.setUuid(entity.getUuid());
        dto.setName(entity.getName());
        dto.setVersion(entity.getVersion());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }

    public static Platform toEntity(PlatformRequest request) {
        if (request == null) return null;
        Platform entity = new Platform();
        entity.setName(request.getName());
        entity.setVersion(request.getVersion());
        return entity;
    }
}
