-- liquibase formatted sql
-- changeset yoevent:1-init-schema
CREATE TABLE event_type (
    type_id UUID PRIMARY KEY,
    tenant_id UUID,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(255)
);

CREATE TABLE event_category (
    category_id UUID PRIMARY KEY,
    tenant_id UUID, -- Logical link
    name VARCHAR(255) NOT NULL,
    icon VARCHAR(255)
);

CREATE TABLE event (
    event_id UUID PRIMARY KEY,
    tenant_id UUID, -- Logical link
    organizer_id UUID, -- Logical link to users
    event_type_id UUID REFERENCES event_type(type_id),
    category_id UUID REFERENCES event_category(category_id),
    title VARCHAR(255) NOT NULL,
    description TEXT,
    format VARCHAR(255),
    status VARCHAR(255),
    visibility VARCHAR(255),
    cover_image VARCHAR(255),
    max_capacity INTEGER,
    is_paid BOOLEAN DEFAULT FALSE,
    currency VARCHAR(10),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE event_schedule (
    schedule_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID REFERENCES event(event_id) ON DELETE CASCADE,
    start_datetime TIMESTAMP NOT NULL,
    end_datetime TIMESTAMP NOT NULL,
    timezone VARCHAR(50),
    recurrence_rule VARCHAR(255)
);

CREATE TABLE event_location (
    location_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID REFERENCES event(event_id) ON DELETE CASCADE,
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
    setting_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID REFERENCES event(event_id) ON DELETE CASCADE,
    allow_waitlist BOOLEAN DEFAULT FALSE,
    require_approval BOOLEAN DEFAULT FALSE,
    show_attendee_count BOOLEAN DEFAULT TRUE,
    enable_networking BOOLEAN DEFAULT TRUE,
    enable_live_stream BOOLEAN DEFAULT FALSE,
    custom_fields JSONB -- Better for flexible fields
);

CREATE TABLE event_analytics (
    analytics_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID REFERENCES event(event_id) ON DELETE CASCADE,
    total_registrations INTEGER DEFAULT 0,
    total_check_ins INTEGER DEFAULT 0,
    total_revenue DECIMAL(19,4) DEFAULT 0,
    page_views INTEGER DEFAULT 0,
    record_date DATE DEFAULT CURRENT_DATE
);

CREATE TABLE track (
    track_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID REFERENCES event(event_id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    capacity INTEGER
);

CREATE TABLE session (
    session_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID REFERENCES event(event_id) ON DELETE CASCADE,
    track_id UUID REFERENCES track(track_id) ON DELETE SET NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    type VARCHAR(255),
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    max_capacity INTEGER,
    is_recorded BOOLEAN DEFAULT FALSE,
    recording_url VARCHAR(255),
    cover_image VARCHAR(255)
);

CREATE TABLE session_speaker (
    id UUID PRIMARY KEY,
    tenant_id UUID,
    session_id UUID REFERENCES session(session_id) ON DELETE CASCADE,
    speaker_id UUID, -- Logical link
    role VARCHAR(255),
    image_url VARCHAR(255)
);

CREATE TABLE session_attendee (
    id UUID PRIMARY KEY,
    tenant_id UUID,
    session_id UUID REFERENCES session(session_id) ON DELETE CASCADE,
    registration_id UUID, -- Logical link
    checked_in BOOLEAN DEFAULT FALSE
);

CREATE TABLE exhibitor (
    exhibitor_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID REFERENCES event(event_id) ON DELETE CASCADE,
    user_id UUID, -- Logical link
    company_name VARCHAR(255) NOT NULL,
    logo VARCHAR(255),
    booth_number VARCHAR(255),
    website VARCHAR(255),
    status VARCHAR(255)
);

CREATE TABLE sponsorship_package (
    package_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID REFERENCES event(event_id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    price DECIMAL(19,4) NOT NULL,
    benefits TEXT,
    max_sponsors INTEGER
);

CREATE TABLE sponsor (
    sponsor_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID REFERENCES event(event_id) ON DELETE CASCADE,
    user_id UUID, -- Logical link
    package_id UUID REFERENCES sponsorship_package(package_id),
    company_name VARCHAR(255) NOT NULL,
    logo VARCHAR(255),
    sponsorship_amount DECIMAL(19,4),
    status VARCHAR(255)
);

CREATE TABLE announcement (
    announcement_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID REFERENCES event(event_id) ON DELETE CASCADE,
    author_id UUID, -- Logical link
    title VARCHAR(255) NOT NULL,
    content TEXT,
    published_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_pinned BOOLEAN DEFAULT FALSE
);

CREATE TABLE qa_question (
    question_id UUID PRIMARY KEY,
    tenant_id UUID,
    session_id UUID REFERENCES session(session_id) ON DELETE CASCADE,
    user_id UUID, -- Logical link
    question_text TEXT NOT NULL,
    is_anonymous BOOLEAN DEFAULT FALSE,
    is_answered BOOLEAN DEFAULT FALSE,
    answer_text TEXT,
    upvotes INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE poll (
    poll_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID REFERENCES event(event_id) ON DELETE CASCADE,
    session_id UUID REFERENCES session(session_id) ON DELETE CASCADE,
    question VARCHAR(255) NOT NULL,
    options JSONB, -- Better for options
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE poll_response (
    response_id UUID PRIMARY KEY,
    tenant_id UUID,
    poll_id UUID REFERENCES poll(poll_id) ON DELETE CASCADE,
    user_id UUID, -- Logical link
    selected_option VARCHAR(255) NOT NULL,
    responded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE feedback (
    feedback_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID REFERENCES event(event_id) ON DELETE CASCADE,
    session_id UUID REFERENCES session(session_id) ON DELETE SET NULL,
    user_id UUID, -- Logical link
    rating INTEGER CHECK (rating >= 1 AND rating <= 5),
    comment TEXT,
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE networking (
    connection_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID REFERENCES event(event_id) ON DELETE CASCADE,
    user_id1 UUID, -- Logical link
    user_id2 UUID, -- Logical link
    status VARCHAR(255),
    connected_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

