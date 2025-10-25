-- Gateway API Permission indexes
CREATE UNIQUE INDEX IF NOT EXISTS ux_gateway_api_permission_app_perm ON gateway_api_permission (app_id, permission);
CREATE INDEX IF NOT EXISTS idx_gateway_api_permission_app_id ON gateway_api_permission (app_id);
