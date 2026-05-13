-- liquibase formatted sql
-- changeset yoevent:1-init-schema
CREATE TABLE event_type (
    type_id UUID,
    name VARCHAR(255),
    description VARCHAR(255)
);

CREATE TABLE event_category (
    category_id UUID,
    tenant_id UUID,
    name VARCHAR(255),
    icon VARCHAR(255)
);

CREATE TABLE event (
    event_id UUID,
    tenant_id UUID,
    organizer_id UUID,
    event_type_id UUID,
    category_id UUID,
    title VARCHAR(255),
    description VARCHAR(255),
    format VARCHAR(255),
    status VARCHAR(255),
    visibility VARCHAR(255),
    cover_image VARCHAR(255),
    max_capacity INTEGER,
    is_paid BOOLEAN,
    currency VARCHAR(255),
    created_at TIMESTAMP
);

CREATE TABLE event_schedule (
    schedule_id UUID,
    event_id UUID,
    start_datetime TIMESTAMP,
    end_datetime TIMESTAMP,
    timezone VARCHAR(255),
    recurrence_rule VARCHAR(255)
);

CREATE TABLE event_location (
    location_id UUID,
    event_id UUID,
    type VARCHAR(255),
    venue_name VARCHAR(255),
    address VARCHAR(255),
    city VARCHAR(255),
    country VARCHAR(255),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    virtual_platform VARCHAR(255),
    virtual_link VARCHAR(255)
);

CREATE TABLE event_settings (
    setting_id UUID,
    event_id UUID,
    allow_waitlist BOOLEAN,
    require_approval BOOLEAN,
    show_attendee_count BOOLEAN,
    enable_networking BOOLEAN,
    enable_live_stream BOOLEAN,
    custom_fields VARCHAR(255)
);

CREATE TABLE event_analytics (
    analytics_id UUID,
    event_id UUID,
    total_registrations INTEGER,
    total_check_ins INTEGER,
    total_revenue DECIMAL(19,4),
    page_views INTEGER,
    record_date DATE
);

CREATE TABLE track (
    track_id UUID,
    event_id UUID,
    name VARCHAR(255),
    description VARCHAR(255),
    capacity INTEGER
);

CREATE TABLE session (
    session_id UUID,
    event_id UUID,
    track_id UUID,
    title VARCHAR(255),
    description VARCHAR(255),
    type VARCHAR(255),
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    max_capacity INTEGER,
    is_recorded BOOLEAN,
    recording_url VARCHAR(255)
);

CREATE TABLE session_speaker (
    id UUID PRIMARY KEY,
    session_id UUID,
    speaker_id UUID,
    role VARCHAR(255)
);

CREATE TABLE session_attendee (
    id UUID PRIMARY KEY,
    session_id UUID,
    registration_id UUID,
    checked_in BOOLEAN
);

CREATE TABLE exhibitor (
    exhibitor_id UUID,
    event_id UUID,
    user_id UUID,
    company_name VARCHAR(255),
    logo VARCHAR(255),
    booth_number VARCHAR(255),
    website VARCHAR(255),
    status VARCHAR(255)
);

CREATE TABLE sponsorship_package (
    package_id UUID,
    event_id UUID,
    name VARCHAR(255),
    price DECIMAL(19,4),
    benefits VARCHAR(255),
    max_sponsors INTEGER
);

CREATE TABLE sponsor (
    sponsor_id UUID,
    event_id UUID,
    user_id UUID,
    package_id UUID,
    company_name VARCHAR(255),
    logo VARCHAR(255),
    sponsorship_amount DECIMAL(19,4),
    status VARCHAR(255)
);

CREATE TABLE announcement (
    announcement_id UUID,
    event_id UUID,
    author_id UUID,
    title VARCHAR(255),
    content VARCHAR(255),
    published_at TIMESTAMP,
    is_pinned BOOLEAN
);

CREATE TABLE qa_question (
    question_id UUID,
    session_id UUID,
    user_id UUID,
    question_text VARCHAR(255),
    is_anonymous BOOLEAN,
    is_answered BOOLEAN,
    answer_text VARCHAR(255),
    upvotes INTEGER,
    created_at TIMESTAMP
);

CREATE TABLE poll (
    poll_id UUID,
    event_id UUID,
    session_id UUID,
    question VARCHAR(255),
    options VARCHAR(255),
    is_active BOOLEAN,
    created_at TIMESTAMP
);

CREATE TABLE poll_response (
    response_id UUID,
    poll_id UUID,
    user_id UUID,
    selected_option VARCHAR(255),
    responded_at TIMESTAMP
);

CREATE TABLE feedback (
    feedback_id UUID,
    event_id UUID,
    session_id UUID,
    user_id UUID,
    rating INTEGER,
    comment VARCHAR(255),
    submitted_at TIMESTAMP
);

CREATE TABLE networking (
    connection_id UUID,
    event_id UUID,
    user_id1 UUID,
    user_id2 UUID,
    status VARCHAR(255),
    connected_at TIMESTAMP
);

