CREATE INDEX idx_status_merchant ON merchant_activity(status, merchant_id);

CREATE INDEX idx_product_status_event ON merchant_activity(product, status, event_type);

CREATE INDEX idx_status_timestamp ON merchant_activity(status, event_timestamp);