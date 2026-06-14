-- liquibase formatted sql

-- changeset yoevent:9-analytics-hardening-columns
ALTER TABLE event_analytics ADD COLUMN IF NOT EXISTS registered_count INTEGER DEFAULT 0;
ALTER TABLE event_analytics ADD COLUMN IF NOT EXISTS average_rating NUMERIC(4,2);

-- changeset yoevent:9-performance-indexes
CREATE INDEX IF NOT EXISTS idx_event_tenant_id ON event(tenant_id);
CREATE INDEX IF NOT EXISTS idx_session_event_id ON session(event_id);
CREATE INDEX IF NOT EXISTS idx_feedback_event_id ON feedback(event_id);
CREATE INDEX IF NOT EXISTS idx_poll_event_id ON poll(event_id);
-- qa_question is linked to a session (it has no event_id column), so index session_id.
CREATE INDEX IF NOT EXISTS idx_qa_question_session_id ON qa_question(session_id);
CREATE INDEX IF NOT EXISTS idx_announcement_event_id ON announcement(event_id);
CREATE INDEX IF NOT EXISTS idx_sponsor_event_id ON sponsor(event_id);
CREATE INDEX IF NOT EXISTS idx_exhibitor_event_id ON exhibitor(event_id);
CREATE INDEX IF NOT EXISTS idx_saved_event_user_id ON saved_event(user_id);
CREATE INDEX IF NOT EXISTS idx_event_status ON event(status);
-- event start dates live on event_schedule (event has no start_date column).
CREATE INDEX IF NOT EXISTS idx_event_schedule_start_datetime ON event_schedule(start_datetime);

-- changeset yoevent:9-poll-response-unique
CREATE UNIQUE INDEX IF NOT EXISTS uq_poll_response_user_poll ON poll_response(poll_id, user_id);
