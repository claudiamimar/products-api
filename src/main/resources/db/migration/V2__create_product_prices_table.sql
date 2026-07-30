CREATE TABLE product_prices (
    id         BIGSERIAL      PRIMARY KEY,
    product_id BIGINT         NOT NULL,
    value      NUMERIC(19, 4) NOT NULL,
    init_date  DATE           NOT NULL,
    end_date   DATE,
    created_at TIMESTAMPTZ    NOT NULL DEFAULT now(),
    CONSTRAINT fk_prices_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    CONSTRAINT chk_price_positive CHECK (value > 0),
    CONSTRAINT chk_dates_order CHECK (end_date IS NULL OR init_date < end_date)
);
