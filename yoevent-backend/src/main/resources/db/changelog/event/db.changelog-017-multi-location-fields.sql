-- liquibase formatted sql
-- changeset yoevent:17-multi-location-fields

ALTER TABLE volunteer_opening ADD COLUMN IF NOT EXISTS location_id UUID REFERENCES event_location(location_id) ON DELETE SET NULL;
ALTER TABLE qa_question ADD COLUMN IF NOT EXISTS location_id UUID REFERENCES event_location(location_id) ON DELETE SET NULL;
ALTER TABLE poll ADD COLUMN IF NOT EXISTS location_id UUID REFERENCES event_location(location_id) ON DELETE SET NULL;
ALTER TABLE poll_response ADD COLUMN IF NOT EXISTS location_id UUID REFERENCES event_location(location_id) ON DELETE SET NULL;
ALTER TABLE poll_response ADD COLUMN IF NOT EXISTS session_id UUID REFERENCES session(session_id) ON DELETE CASCADE;
ALTER TABLE networking ADD COLUMN IF NOT EXISTS location_id UUID REFERENCES event_location(location_id) ON DELETE SET NULL;
ALTER TABLE feedback ADD COLUMN IF NOT EXISTS location_id UUID REFERENCES event_location(location_id) ON DELETE SET NULL;
ALTER TABLE announcement ADD COLUMN IF NOT EXISTS location_id UUID REFERENCES event_location(location_id) ON DELETE SET NULL;
ALTER TABLE certificate ADD COLUMN IF NOT EXISTS location_id UUID REFERENCES event_location(location_id) ON DELETE SET NULL;
ALTER TABLE event_schedule ADD COLUMN IF NOT EXISTS location_id UUID REFERENCES event_location(location_id) ON DELETE SET NULL;
ALTER TABLE session ADD COLUMN IF NOT EXISTS location_id UUID REFERENCES event_location(location_id) ON DELETE SET NULL;
ALTER TABLE event_analytics ADD COLUMN IF NOT EXISTS location_id UUID REFERENCES event_location(location_id) ON DELETE SET NULL;
ALTER TABLE staff_member ADD COLUMN IF NOT EXISTS working_days VARCHAR(255);
ALTER TABLE staff_member ADD COLUMN IF NOT EXISTS working_hours VARCHAR(255);
ALTER TABLE staff_member ADD COLUMN IF NOT EXISTS shift VARCHAR(255);
