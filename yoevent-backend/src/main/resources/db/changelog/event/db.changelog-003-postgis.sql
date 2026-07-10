--liquibase formatted sql

--changeset yoevent:003-postgis-geosearch
-- Enable PostGIS extension (idempotent)
CREATE EXTENSION IF NOT EXISTS postgis;

-- Add geography point column to event_location for spatial indexing
ALTER TABLE event_location
    ADD COLUMN IF NOT EXISTS geo_point GEOGRAPHY(Point, 4326);

-- Backfill geo_point from existing lat/lon values
UPDATE event_location
SET geo_point = ST_SetSRID(ST_MakePoint(longitude, latitude), 4326)::GEOGRAPHY
WHERE latitude IS NOT NULL
  AND longitude IS NOT NULL;

-- Spatial index for fast radius queries
CREATE INDEX IF NOT EXISTS idx_event_location_geo_point
    ON event_location USING GIST (geo_point);

--rollback ALTER TABLE event_location DROP COLUMN IF EXISTS geo_point;
--rollback DROP INDEX IF EXISTS idx_event_location_geo_point;
