package com.yoevent.auth_service.infrastructure.web.mapper;

import com.yoevent.auth_service.domain.model.Platform;
import com.yoevent.auth_service.infrastructure.web.dto.PlatformRequest;
import com.yoevent.auth_service.infrastructure.web.dto.PlatformResponse;


public class PlatformMapper {

    public static PlatformResponse toResponse(Platform domain) {
        if (domain == null) return null;
        return PlatformResponse.builder()
                .uuid(domain.getUuid())
                .name(domain.getName())
                .version(domain.getVersion())
                .createdAt(domain.getCreatedAt())
                .build();
    }

    public static Platform toDomain(PlatformRequest request) {
        if (request == null) return null;
        return Platform.builder()
                .name(request.getName())
                .version(request.getVersion())
                .build();
    }
}
