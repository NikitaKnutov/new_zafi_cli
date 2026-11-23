ALTER TABLE conversion
    ADD COLUMN IF NOT EXISTS commission_sum numeric(19, 8),
    ADD COLUMN IF NOT EXISTS commission_currency_id BIGINT REFERENCES ref_common_reference (id),
    ADD COLUMN IF NOT EXISTS commission_source varchar(50);

ALTER TABLE conversion_aud
    ADD COLUMN IF NOT EXISTS commission_sum numeric(19, 8),
    ADD COLUMN IF NOT EXISTS commission_currency_id BIGINT,
    ADD COLUMN IF NOT EXISTS commission_source varchar(50);

ALTER TABLE conversion
    ADD CONSTRAINT conversion_commission_source_check
        CHECK (commission_source IS NULL OR commission_source IN ('CURRENT', 'TARGET'));
