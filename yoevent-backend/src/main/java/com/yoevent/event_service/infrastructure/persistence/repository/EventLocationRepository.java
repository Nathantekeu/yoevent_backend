package com.yoevent.event_service.infrastructure.persistence.repository;

import com.yoevent.event_service.infrastructure.persistence.entity.EventLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;


@Repository
public interface EventLocationRepository extends JpaRepository<EventLocation, UUID> {

    /**
     * Find all event locations within {@code radiusMeters} metres of the given
     * latitude / longitude using PostGIS {@code ST_DWithin} on the indexed
     * {@code geo_point} geography column.
     *
     * @param lat          WGS-84 latitude of the search origin
     * @param lon          WGS-84 longitude of the search origin
     * @param radiusMeters search radius in metres (e.g. 5000 = 5 km)
     * @return locations ordered by ascending distance from the origin
     */
    @Query(value = """
            SELECT *
              FROM event_location
             WHERE geo_point IS NOT NULL
               AND (:tenantId IS NULL OR tenant_id::text = :tenantId)
               AND ST_DWithin(
                     geo_point,
                     ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::GEOGRAPHY,
                     :radiusMeters
                   )
             ORDER BY geo_point <-> ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::GEOGRAPHY
            """,
           nativeQuery = true)
    List<EventLocation> findWithinRadius(
            @Param("lat") double lat,
            @Param("lon") double lon,
            @Param("radiusMeters") double radiusMeters,
            @Param("tenantId") String tenantId);

    /**
     * Sync the {@code geo_point} column from the stored latitude/longitude
     * for a single location record (called after lat/lon is updated).
     */
    @Modifying
    @Transactional
    @Query(value = """
            UPDATE event_location
               SET geo_point = ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::GEOGRAPHY
             WHERE location_id = :locationId
            """,
           nativeQuery = true)
    void syncGeoPoint(
            @Param("locationId") UUID locationId,
            @Param("lat") double lat,
            @Param("lon") double lon);
}