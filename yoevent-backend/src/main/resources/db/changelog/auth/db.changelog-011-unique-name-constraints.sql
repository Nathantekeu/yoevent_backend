-- liquibase formatted sql

-- changeset yoevent:11-deduplicate-roles
-- Remove duplicate role rows, keeping the oldest (lowest ctid) per name
DELETE FROM role
WHERE ctid NOT IN (
    SELECT MIN(ctid)
    FROM role
    GROUP BY name
);

-- changeset yoevent:11-unique-role-name
ALTER TABLE role ADD CONSTRAINT uq_role_name UNIQUE (name);

-- changeset yoevent:11-deduplicate-subscription-plans
-- Remove duplicate subscription_plan rows, keeping the oldest per name
DELETE FROM subscription_plan
WHERE ctid NOT IN (
    SELECT MIN(ctid)
    FROM subscription_plan
    GROUP BY name
);

-- changeset yoevent:11-unique-subscription-plan-name
ALTER TABLE subscription_plan ADD CONSTRAINT uq_subscription_plan_name UNIQUE (name);
