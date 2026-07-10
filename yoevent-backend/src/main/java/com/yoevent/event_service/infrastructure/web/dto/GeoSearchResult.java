package com.yoevent.event_service.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Response DTO for an event location returned by a geo-search query.
 * Includes distance from the search origin (computed by PostGIS).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeoSearchResult {

    private UUID locationId;
    private UUID eventId;
    private String venueName;
    private String address;
    private String city;
    private String country;
    private Double latitude;
    private Double longitude;
    /** Straight-line distance in kilometres from the search origin. */
    private Double distanceKm;
}
