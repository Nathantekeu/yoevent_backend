package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.Session;

public final class SessionEntityMapper {

    private SessionEntityMapper() {
    }

    public static Session toDomain(com.yoevent.event_service.infrastructure.persistence.entity.Session e) {
        if (e == null) return null;
        return Session.builder()
                                .sessionId(e.getSessionId())
                .tenantId(e.getTenantId())
                .title(e.getTitle())
                .description(e.getDescription())
                .type(e.getType())
                .startTime(e.getStartTime())
                .endTime(e.getEndTime())
                .maxCapacity(e.getMaxCapacity())
                .isRecorded(e.getIsRecorded())
                .recordingUrl(e.getRecordingUrl())
                .coverImage(e.getCoverImage())
                .event(e.getEvent() != null ? RelationRefs.eventDomain(e.getEvent().getEventId()) : null)
                .track(e.getTrack() != null ? RelationRefs.trackDomain(e.getTrack().getTrackId()) : null)
                .locationId(e.getLocationId())
                .build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.Session toEntity(Session d) {
        if (d == null) return null;
        return com.yoevent.event_service.infrastructure.persistence.entity.Session.builder()
                                .sessionId(d.getSessionId())
                .tenantId(d.getTenantId())
                .title(d.getTitle())
                .description(d.getDescription())
                .type(d.getType())
                .startTime(d.getStartTime())
                .endTime(d.getEndTime())
                .maxCapacity(d.getMaxCapacity())
                .isRecorded(d.getIsRecorded())
                .recordingUrl(d.getRecordingUrl())
                .coverImage(d.getCoverImage())
                .event(d.getEvent() != null ? RelationRefs.eventEntity(d.getEvent().getEventId()) : null)
                .track(d.getTrack() != null ? RelationRefs.trackEntity(d.getTrack().getTrackId()) : null)
                .locationId(d.getLocationId())
                .build();
    }
}
