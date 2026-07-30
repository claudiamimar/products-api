CREATE INDEX idx_prices_product_id ON product_prices (product_id);

CREATE INDEX idx_prices_product_date ON product_prices (product_id, init_date, end_date);
