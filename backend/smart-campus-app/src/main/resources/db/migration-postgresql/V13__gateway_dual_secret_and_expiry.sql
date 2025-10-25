-- Gateway API Key: dual secret rotation support and validity window
-- 1) Previous secret storage (plain or ref)
ALTER TABLE gateway_api_key
    ADD COLUMN IF NOT EXISTS previous_api_secret VARCHAR(255),
    ADD COLUMN IF NOT EXISTS previous_api_secret_ref VARCHAR(255),
    ADD COLUMN IF NOT EXISTS prev_secret_valid_to TIMESTAMPTZ NULL,
    ADD COLUMN IF NOT EXISTS valid_from TIMESTAMPTZ NULL,
    ADD COLUMN IF NOT EXISTS valid_to TIMESTAMPTZ NULL;

-- 2) Indexes and constraints
CREATE UNIQUE INDEX IF NOT EXISTS ux_gateway_api_key_api_key ON gateway_api_key (api_key);
CREATE INDEX IF NOT EXISTS idx_gateway_api_key_app_id ON gateway_api_key (app_id);
CREATE INDEX IF NOT EXISTS idx_gateway_api_key_status ON gateway_api_key (status);
