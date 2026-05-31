-- V1: Create core schema for Order Pricing & Promotion Engine

CREATE TABLE products (
    id         BIGSERIAL PRIMARY KEY,
    sku        VARCHAR(50)    NOT NULL UNIQUE,
    name       VARCHAR(255)   NOT NULL,
    price      NUMERIC(19, 2) NOT NULL CHECK (price > 0),
    created_at TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP      NOT NULL DEFAULT NOW()
);

CREATE TABLE promotions (
    id          BIGSERIAL PRIMARY KEY,
    type        VARCHAR(50)  NOT NULL,
    description VARCHAR(255) NOT NULL,
    config      JSONB        NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE coupons (
    id              BIGSERIAL PRIMARY KEY,
    code            VARCHAR(50)    NOT NULL UNIQUE,
    discount_amount NUMERIC(19, 2) NOT NULL CHECK (discount_amount > 0),
    active          BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP      NOT NULL DEFAULT NOW()
);

CREATE TABLE orders (
    id            BIGSERIAL PRIMARY KEY,
    customer_type VARCHAR(20)    NOT NULL,
    coupon_code   VARCHAR(50),
    subtotal      NUMERIC(19, 2) NOT NULL,
    discount      NUMERIC(19, 2) NOT NULL,
    final_price   NUMERIC(19, 2) NOT NULL,
    created_at    TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMP      NOT NULL DEFAULT NOW()
);

CREATE TABLE order_items (
    id         BIGSERIAL PRIMARY KEY,
    order_id   BIGINT         NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    sku        VARCHAR(50)    NOT NULL,
    price      NUMERIC(19, 2) NOT NULL,
    quantity   INTEGER        NOT NULL CHECK (quantity > 0),
    created_at TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP      NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_products_sku ON products (sku);
CREATE INDEX idx_promotions_type_active ON promotions (type, active);
CREATE INDEX idx_coupons_code_active ON coupons (code, active);
CREATE INDEX idx_order_items_order_id ON order_items (order_id);
