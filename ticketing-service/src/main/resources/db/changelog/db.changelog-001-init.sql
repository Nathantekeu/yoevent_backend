-- liquibase formatted sql
-- changeset yoevent:1-init-schema
CREATE TABLE ticket_type (
    ticket_id UUID,
    event_id UUID,
    name VARCHAR(255),
    description VARCHAR(255),
    price DECIMAL(19,4),
    currency VARCHAR(255),
    quantity_available INTEGER,
    quantity_sold INTEGER,
    sale_start TIMESTAMP,
    sale_end TIMESTAMP,
    max_per_order INTEGER
);

CREATE TABLE coupon (
    coupon_id UUID,
    tenant_id UUID,
    event_id UUID,
    code VARCHAR(255),
    type VARCHAR(255),
    value DECIMAL(19,4),
    max_uses INTEGER,
    used_count INTEGER,
    expiry_date TIMESTAMP
);

CREATE TABLE registration (
    registration_id UUID,
    event_id UUID,
    user_id UUID,
    ticket_type_id UUID,
    status VARCHAR(255),
    registered_at TIMESTAMP,
    confirmation_code VARCHAR(255),
    checked_in BOOLEAN,
    checked_in_at TIMESTAMP,
    qr_code VARCHAR(255)
);

CREATE TABLE orders (
    order_id UUID,
    tenant_id UUID,
    user_id UUID,
    event_id UUID,
    total_amount DECIMAL(19,4),
    discount_amount DECIMAL(19,4),
    status VARCHAR(255),
    created_at TIMESTAMP
);

CREATE TABLE order_items (
    item_id UUID,
    order_id UUID,
    ticket_type_id UUID,
    quantity INTEGER,
    unit_price DECIMAL(19,4),
    subtotal DECIMAL(19,4)
);

