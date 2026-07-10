-- liquibase formatted sql
-- changeset yoevent:1-init-schema
CREATE TABLE ticket_type (
    ticket_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID NOT NULL, -- Logical link to event-service
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price DECIMAL(19,4) NOT NULL,
    currency VARCHAR(10) DEFAULT 'USD',
    quantity_available INTEGER NOT NULL,
    quantity_sold INTEGER DEFAULT 0,
    sale_start TIMESTAMP,
    sale_end TIMESTAMP,
    max_per_order INTEGER DEFAULT 10
);

CREATE TABLE coupon (
    coupon_id UUID PRIMARY KEY,
    tenant_id UUID, -- Logical link
    event_id UUID, -- Logical link
    code VARCHAR(50) UNIQUE NOT NULL,
    type VARCHAR(20) NOT NULL, -- PERCENTAGE, FIXED
    value DECIMAL(19,4) NOT NULL,
    max_uses INTEGER,
    used_count INTEGER DEFAULT 0,
    expiry_date TIMESTAMP
);

CREATE TABLE registration (
    registration_id UUID PRIMARY KEY,
    tenant_id UUID,
    event_id UUID NOT NULL, -- Logical link
    user_id UUID NOT NULL, -- Logical link
    ticket_type_id UUID REFERENCES ticket_type(ticket_id),
    status VARCHAR(20) DEFAULT 'PENDING',
    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    confirmation_code VARCHAR(50) UNIQUE,
    checked_in BOOLEAN DEFAULT FALSE,
    checked_in_at TIMESTAMP,
    qr_code TEXT
);

CREATE TABLE orders (
    order_id UUID PRIMARY KEY,
    tenant_id UUID, -- Logical link
    user_id UUID NOT NULL, -- Logical link
    event_id UUID NOT NULL, -- Logical link
    total_amount DECIMAL(19,4) NOT NULL,
    discount_amount DECIMAL(19,4) DEFAULT 0,
    status VARCHAR(20) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE order_items (
    item_id UUID PRIMARY KEY,
    tenant_id UUID,
    order_id UUID REFERENCES orders(order_id) ON DELETE CASCADE,
    ticket_type_id UUID REFERENCES ticket_type(ticket_id),
    quantity INTEGER NOT NULL,
    unit_price DECIMAL(19,4) NOT NULL,
    subtotal DECIMAL(19,4) NOT NULL
);

