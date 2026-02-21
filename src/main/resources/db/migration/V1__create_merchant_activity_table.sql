CREATE TABLE merchant_activity (
                                   event_id UUID PRIMARY KEY,
                                   merchant_id VARCHAR(50) NOT NULL,
                                   event_timestamp TIMESTAMP NOT NULL,
                                   product VARCHAR(50) NOT NULL,
                                   event_type VARCHAR(50) NOT NULL,
                                   amount NUMERIC(18,2) NOT NULL,
                                   status VARCHAR(20) NOT NULL,
                                   channel VARCHAR(20),
                                   region VARCHAR(100), -- Removed NOT NULL for safety
                                   merchant_tier VARCHAR(20)
);