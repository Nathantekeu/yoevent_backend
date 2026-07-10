-- liquibase formatted sql
-- changeset yoevent:10-seed-subscription-plans

INSERT INTO subscription_plan (plan_id, name, price, billing_cycle, max_events, max_users, max_attendees_per_event, features_enabled, created_at)
VALUES
  ('00000000-0000-0000-0000-000000000001', 'FREE',    0.00,  'MONTHLY', 3,         1,   100,  'basic_listing',                             NOW()),
  ('00000000-0000-0000-0000-000000000002', 'BASIC',   29.00, 'MONTHLY', 20,        5,   1000, 'basic_listing,paid_events,team_members',     NOW()),
  ('00000000-0000-0000-0000-000000000003', 'PREMIUM', 99.00, 'MONTHLY', NULL,      NULL, NULL, 'all_features,custom_domain,advanced_brand', NOW())
ON CONFLICT (plan_id) DO NOTHING;
