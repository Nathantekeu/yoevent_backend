package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.PollResponse;

public final class PollResponseEntityMapper {

    private PollResponseEntityMapper() {
    }

    public static PollResponse toDomain(com.yoevent.event_service.infrastructure.persistence.entity.PollResponse e) {
        if (e == null) return null;
        return PollResponse.builder()
                                .responseId(e.getResponseId())
                .tenantId(e.getTenantId())
                .userId(e.getUserId())
                .selectedOption(e.getSelectedOption())
                .respondedAt(e.getRespondedAt())
                .poll(e.getPoll() != null ? RelationRefs.pollDomain(e.getPoll().getPollId()) : null)
                .locationId(e.getLocationId())
                .sessionId(e.getSessionId())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.PollResponse toEntity(PollResponse d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.PollResponse.builder()
                                .responseId(d.getResponseId())
                .tenantId(d.getTenantId())
                .userId(d.getUserId())
                .selectedOption(d.getSelectedOption())
                .respondedAt(d.getRespondedAt())
                .poll(d.getPoll() != null ? RelationRefs.pollEntity(d.getPoll().getPollId()) : null)
                .locationId(d.getLocationId())
                .sessionId(d.getSessionId())
                .build();
    }
}
