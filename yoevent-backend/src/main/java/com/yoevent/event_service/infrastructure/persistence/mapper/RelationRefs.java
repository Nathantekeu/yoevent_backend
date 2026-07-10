package com.yoevent.event_service.infrastructure.persistence.mapper;

import com.yoevent.event_service.domain.model.Event;
import com.yoevent.event_service.domain.model.EventCategory;
import com.yoevent.event_service.domain.model.EventType;
import com.yoevent.event_service.domain.model.Poll;
import com.yoevent.event_service.domain.model.Session;
import com.yoevent.event_service.domain.model.SponsorshipPackage;
import com.yoevent.event_service.domain.model.Track;

import java.util.UUID;

public final class RelationRefs {

    private RelationRefs() {
    }

    public static Event eventDomain(UUID eventId) {
        if (eventId == null) {
            return null;
        }
        return Event.builder().eventId(eventId).build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.Event eventEntity(UUID eventId) {
        if (eventId == null) {
            return null;
        }
        return com.yoevent.event_service.infrastructure.persistence.entity.Event.builder()
                .eventId(eventId)
                .build();
    }

    public static EventType eventTypeDomain(UUID typeId) {
        if (typeId == null) {
            return null;
        }
        return EventType.builder().typeId(typeId).build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.EventType eventTypeEntity(UUID typeId) {
        if (typeId == null) {
            return null;
        }
        return com.yoevent.event_service.infrastructure.persistence.entity.EventType.builder()
                .typeId(typeId)
                .build();
    }

    public static EventCategory eventCategoryDomain(UUID categoryId) {
        if (categoryId == null) {
            return null;
        }
        return EventCategory.builder().categoryId(categoryId).build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.EventCategory eventCategoryEntity(UUID categoryId) {
        if (categoryId == null) {
            return null;
        }
        return com.yoevent.event_service.infrastructure.persistence.entity.EventCategory.builder()
                .categoryId(categoryId)
                .build();
    }

    public static Track trackDomain(UUID trackId) {
        if (trackId == null) {
            return null;
        }
        return Track.builder().trackId(trackId).build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.Track trackEntity(UUID trackId) {
        if (trackId == null) {
            return null;
        }
        return com.yoevent.event_service.infrastructure.persistence.entity.Track.builder()
                .trackId(trackId)
                .build();
    }

    public static Session sessionDomain(UUID sessionId) {
        if (sessionId == null) {
            return null;
        }
        return Session.builder().sessionId(sessionId).build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.Session sessionEntity(UUID sessionId) {
        if (sessionId == null) {
            return null;
        }
        return com.yoevent.event_service.infrastructure.persistence.entity.Session.builder()
                .sessionId(sessionId)
                .build();
    }

    public static Poll pollDomain(UUID pollId) {
        if (pollId == null) {
            return null;
        }
        return Poll.builder().pollId(pollId).build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.Poll pollEntity(UUID pollId) {
        if (pollId == null) {
            return null;
        }
        return com.yoevent.event_service.infrastructure.persistence.entity.Poll.builder()
                .pollId(pollId)
                .build();
    }

    public static SponsorshipPackage sponsorshipPackageDomain(UUID packageId) {
        if (packageId == null) {
            return null;
        }
        return SponsorshipPackage.builder().packageId(packageId).build();
    }

    public static com.yoevent.event_service.infrastructure.persistence.entity.SponsorshipPackage sponsorshipPackageEntity(UUID packageId) {
        if (packageId == null) {
            return null;
        }
        return com.yoevent.event_service.infrastructure.persistence.entity.SponsorshipPackage.builder()
                .packageId(packageId)
                .build();
    }
}
