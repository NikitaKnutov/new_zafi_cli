ALTER TABLE output
    ALTER COLUMN attachment_id DROP NOT NULL;

ALTER TABLE output_aud
    ALTER COLUMN attachment_id DROP NOT NULL;
