-- Liquibase formatted SQL
-- changeset yoevent:19-people-consolidation splitStatements:false

-- 1. Create organizations
CREATE TABLE organizations (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(50),
    website VARCHAR(255),
    logo VARCHAR(255),
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 2. Create roles
CREATE TABLE roles (
    id UUID PRIMARY KEY,
    tenant_id UUID,
    name VARCHAR(255) NOT NULL,
    category VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    CONSTRAINT unique_tenant_role UNIQUE (tenant_id, name)
);

-- Insert system default roles
INSERT INTO roles (id, tenant_id, name, category, description) VALUES
('a0000000-0000-0000-0000-000000000001', NULL, 'Speaker', 'talent', 'Event speakers and presenters'),
('a0000000-0000-0000-0000-000000000002', NULL, 'Staff', 'crew', 'Event crew and operations staff'),
('a0000000-0000-0000-0000-000000000003', NULL, 'Volunteer', 'crew', 'Event helpers and volunteers'),
('a0000000-0000-0000-0000-000000000004', NULL, 'Exhibitor', 'business', 'Booth exhibitors and vendors'),
('a0000000-0000-0000-0000-000000000005', NULL, 'Judge', 'talent', 'Competition judges');

-- 3. Create persons
CREATE TABLE persons (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(50),
    organization_id UUID REFERENCES organizations(id) ON DELETE SET NULL,
    job_title VARCHAR(255),
    bio TEXT,
    profile_photo VARCHAR(255),
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT unique_tenant_email UNIQUE (tenant_id, email)
);

-- 4. Create event_participants
CREATE TABLE event_participants (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    event_id UUID NOT NULL,
    person_id UUID NOT NULL REFERENCES persons(id) ON DELETE CASCADE,
    role_id UUID NOT NULL REFERENCES roles(id) ON DELETE RESTRICT,
    status VARCHAR(50) DEFAULT 'invited',
    badge_id UUID,
    check_in_time TIMESTAMP WITHOUT TIME ZONE,
    check_out_time TIMESTAMP WITHOUT TIME ZONE,
    notes TEXT,
    CONSTRAINT unique_tenant_event_person_role UNIQUE (tenant_id, event_id, person_id, role_id)
);

-- 5. Create assignments
CREATE TABLE assignments (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    event_participant_id UUID NOT NULL REFERENCES event_participants(id) ON DELETE CASCADE,
    session_id UUID,
    location_id UUID,
    task VARCHAR(255),
    team VARCHAR(255),
    supervisor_id UUID REFERENCES persons(id) ON DELETE SET NULL,
    shift_start TIMESTAMP WITHOUT TIME ZONE,
    shift_end TIMESTAMP WITHOUT TIME ZONE,
    hours NUMERIC(5,2),
    notes TEXT
);

-- 6. Add indexes
CREATE INDEX idx_participants_evt_role ON event_participants (tenant_id, event_id, role_id);
CREATE INDEX idx_participants_person ON event_participants (tenant_id, person_id);
CREATE INDEX idx_assignments_session ON assignments (tenant_id, session_id);
CREATE INDEX idx_assignments_location ON assignments (tenant_id, location_id);

-- 7. Migrate existing Sponsor data to organizations and refactor sponsors
INSERT INTO organizations (id, tenant_id, name, type, website, logo)
SELECT DISTINCT gen_random_uuid(), tenant_id, company_name, 'sponsor', website, logo
FROM sponsor
WHERE company_name IS NOT NULL AND company_name <> '';

ALTER TABLE sponsor ADD COLUMN organization_id UUID REFERENCES organizations(id) ON DELETE SET NULL;

UPDATE sponsor s
SET organization_id = (
    SELECT o.id FROM organizations o 
    WHERE o.tenant_id = s.tenant_id AND o.name = s.company_name LIMIT 1
);

-- 8. Migrate existing Exhibitor data to organizations, persons, event_participants, and assignments
INSERT INTO organizations (id, tenant_id, name, type, website, logo)
SELECT DISTINCT gen_random_uuid(), tenant_id, company_name, 'vendor', website, logo
FROM exhibitor
WHERE company_name IS NOT NULL AND company_name <> ''
ON CONFLICT DO NOTHING;

INSERT INTO persons (id, tenant_id, first_name, last_name, email, organization_id)
SELECT DISTINCT 
    gen_random_uuid(), 
    e.tenant_id, 
    COALESCE(NULLIF(SPLIT_PART(e.company_name, ' ', 1), ''), 'Exhibitor'), 
    COALESCE(NULLIF(SPLIT_PART(e.company_name, ' ', 2), ''), 'Rep'), 
    COALESCE(e.email, 'exhibitor_' || e.exhibitor_id || '@yoevent.com'),
    o.id
FROM exhibitor e
LEFT JOIN organizations o ON o.tenant_id = e.tenant_id AND o.name = e.company_name
ON CONFLICT (tenant_id, email) DO NOTHING;

INSERT INTO event_participants (id, tenant_id, event_id, person_id, role_id, status)
SELECT 
    gen_random_uuid(),
    e.tenant_id,
    e.event_id,
    p.id,
    'a0000000-0000-0000-0000-000000000004'::uuid,
    COALESCE(e.status, 'confirmed')
FROM exhibitor e
JOIN organizations o ON o.tenant_id = e.tenant_id AND o.name = e.company_name
JOIN persons p ON p.tenant_id = e.tenant_id AND p.organization_id = o.id
ON CONFLICT (tenant_id, event_id, person_id, role_id) DO NOTHING;

INSERT INTO assignments (id, tenant_id, event_participant_id, location_id, task)
SELECT 
    gen_random_uuid(),
    ep.tenant_id,
    ep.id,
    e.location_id,
    'Exhibiting at booth ' || COALESCE(e.booth_number, '')
FROM event_participants ep
JOIN persons p ON p.id = ep.person_id
JOIN organizations o ON o.id = p.organization_id
JOIN exhibitor e ON e.tenant_id = ep.tenant_id AND e.event_id = ep.event_id AND e.company_name = o.name
WHERE ep.role_id = 'a0000000-0000-0000-0000-000000000004'::uuid;

-- 9. Migrate SessionSpeaker data
INSERT INTO persons (id, tenant_id, first_name, last_name, email, job_title, bio, profile_photo)
SELECT DISTINCT 
    gen_random_uuid(), 
    s.tenant_id, 
    COALESCE(NULLIF(SPLIT_PART(s.name, ' ', 1), ''), 'Speaker'), 
    COALESCE(NULLIF(SPLIT_PART(s.name, ' ', 2), ''), 'Presenter'), 
    'speaker_' || s.id || '@yoevent.com',
    s.title,
    s.bio,
    s.photo_url
FROM session_speaker s
ON CONFLICT (tenant_id, email) DO NOTHING;

INSERT INTO event_participants (id, tenant_id, event_id, person_id, role_id, status)
SELECT DISTINCT
    gen_random_uuid(),
    s.tenant_id,
    s.event_id,
    p.id,
    'a0000000-0000-0000-0000-000000000001'::uuid,
    'confirmed'
FROM session_speaker s
JOIN persons p ON p.tenant_id = s.tenant_id AND p.bio = s.bio AND p.first_name = SPLIT_PART(s.name, ' ', 1)
ON CONFLICT (tenant_id, event_id, person_id, role_id) DO NOTHING;

INSERT INTO assignments (id, tenant_id, event_participant_id, session_id, task)
SELECT 
    gen_random_uuid(),
    ep.tenant_id,
    ep.id,
    s.session_id,
    'Speaker Presenting: ' || COALESCE(s.role, 'Session speaker')
FROM event_participants ep
JOIN persons p ON p.id = ep.person_id
JOIN session_speaker s ON s.tenant_id = ep.tenant_id AND s.event_id = ep.event_id AND SPLIT_PART(s.name, ' ', 1) = p.first_name AND s.bio = p.bio
WHERE ep.role_id = 'a0000000-0000-0000-0000-000000000001'::uuid;

-- 10. Migrate StaffMember data
INSERT INTO persons (id, tenant_id, first_name, last_name, email, phone)
SELECT DISTINCT 
    gen_random_uuid(), 
    s.tenant_id, 
    COALESCE(NULLIF(SPLIT_PART(s.name, ' ', 1), ''), 'Staff'), 
    COALESCE(NULLIF(SPLIT_PART(s.name, ' ', 2), ''), 'Member'), 
    s.email,
    'N/A'
FROM staff_member s
ON CONFLICT (tenant_id, email) DO NOTHING;

INSERT INTO event_participants (id, tenant_id, event_id, person_id, role_id, status, check_in_time)
SELECT DISTINCT
    gen_random_uuid(),
    s.tenant_id,
    s.event_id,
    p.id,
    'a0000000-0000-0000-0000-000000000002'::uuid,
    COALESCE(s.status, 'confirmed'),
    s.check_in_time
FROM staff_member s
JOIN persons p ON p.tenant_id = s.tenant_id AND p.email = s.email
ON CONFLICT (tenant_id, event_id, person_id, role_id) DO NOTHING;

INSERT INTO assignments (id, tenant_id, event_participant_id, location_id, task, shift_start, shift_end, notes)
SELECT 
    gen_random_uuid(),
    ep.tenant_id,
    ep.id,
    s.location_id,
    COALESCE(s.role, 'General Crew'),
    s.shift_start,
    s.shift_end,
    s.notes
FROM event_participants ep
JOIN persons p ON p.id = ep.person_id
JOIN staff_member s ON s.tenant_id = ep.tenant_id AND s.event_id = ep.event_id AND s.email = p.email
WHERE ep.role_id = 'a0000000-0000-0000-0000-000000000002'::uuid;
