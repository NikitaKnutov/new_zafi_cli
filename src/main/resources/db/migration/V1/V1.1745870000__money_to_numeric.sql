-- Migration: convert all money / rate columns from DOUBLE PRECISION to numeric(19, 8).
-- Rationale: float arithmetic is unsafe for money; DOUBLE.toString() may yield
-- scientific notation in templates (e.g. 1.0E7) which breaks UX (issue #13).
-- numeric(19, 8) accommodates fiat (2 decimals) and crypto rates (up to 8 decimals).
-- Forward-only conversion via USING ::numeric is lossless: numeric precision >= double.

-- input
ALTER TABLE input ALTER COLUMN sum TYPE numeric(19, 8) USING sum::numeric;
ALTER TABLE input_aud ALTER COLUMN sum TYPE numeric(19, 8) USING sum::numeric;

-- output
ALTER TABLE output ALTER COLUMN sum                  TYPE numeric(19, 8) USING sum::numeric;
ALTER TABLE output ALTER COLUMN brokerage_commission TYPE numeric(19, 8) USING brokerage_commission::numeric;
ALTER TABLE output ALTER COLUMN other_commission     TYPE numeric(19, 8) USING other_commission::numeric;
ALTER TABLE output ALTER COLUMN total_sum            TYPE numeric(19, 8) USING total_sum::numeric;
ALTER TABLE output ALTER COLUMN total_commission     TYPE numeric(19, 8) USING total_commission::numeric;

ALTER TABLE output_aud ALTER COLUMN sum                  TYPE numeric(19, 8) USING sum::numeric;
ALTER TABLE output_aud ALTER COLUMN brokerage_commission TYPE numeric(19, 8) USING brokerage_commission::numeric;
ALTER TABLE output_aud ALTER COLUMN other_commission     TYPE numeric(19, 8) USING other_commission::numeric;
ALTER TABLE output_aud ALTER COLUMN total_sum            TYPE numeric(19, 8) USING total_sum::numeric;
ALTER TABLE output_aud ALTER COLUMN total_commission     TYPE numeric(19, 8) USING total_commission::numeric;

-- history (not audited)
ALTER TABLE history ALTER COLUMN sum TYPE numeric(19, 8) USING sum::numeric;

-- commission (percent stays double precision: not money, separate concern)
ALTER TABLE commission     ALTER COLUMN commission_sum TYPE numeric(19, 8) USING commission_sum::numeric;
ALTER TABLE commission_aud ALTER COLUMN commission_sum TYPE numeric(19, 8) USING commission_sum::numeric;

-- conversion
ALTER TABLE conversion ALTER COLUMN sum           TYPE numeric(19, 8) USING sum::numeric;
ALTER TABLE conversion ALTER COLUMN exchange_rate TYPE numeric(19, 8) USING exchange_rate::numeric;
ALTER TABLE conversion ALTER COLUMN result_sum    TYPE numeric(19, 8) USING result_sum::numeric;

ALTER TABLE conversion_aud ALTER COLUMN sum           TYPE numeric(19, 8) USING sum::numeric;
ALTER TABLE conversion_aud ALTER COLUMN exchange_rate TYPE numeric(19, 8) USING exchange_rate::numeric;
ALTER TABLE conversion_aud ALTER COLUMN result_sum    TYPE numeric(19, 8) USING result_sum::numeric;
