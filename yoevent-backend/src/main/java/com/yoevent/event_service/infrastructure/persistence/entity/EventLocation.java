package com.yoevent.event_service.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Filter;
import org.locationtech.jts.geom.Point;



@Entity
@Table(name = "event_location")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Filter(name = "tenantFilter", condition = "tenant_id = :tenant_id")
public class EventLocation {
    @Column(name = "tenant_id")
    private UUID tenantId;


    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "location_id")
    private UUID locationId;

    @ManyToOne
    @JoinColumn(name = "event_id")
    private Event event;

    @Column(name = "type")
    private String type;

    @Column(name = "venue_name")
    private String venueName;

    @Column(name = "address")
    private String address;

    @Column(name = "city")
    private String city;

    @Column(name = "country")
    private String country;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "virtual_platform")
    private String virtualPlatform;

    @Column(name = "virtual_link")
    private String virtualLink;

    /**
     * PostGIS geography point (SRID 4326) derived from latitude/longitude.
     * Used for efficient ST_DWithin radius search queries.
     * Stored as GEOGRAPHY(Point, 4326) in PostgreSQL.
     */
    @Column(name = "geo_point", columnDefinition = "geography(Point,4326)")
    private Point geoPoint;

}