-- V12: API Key 秘钥引用列（支持 Vault/KMS）
ALTER TABLE gateway_api_key ADD COLUMN IF NOT EXISTS api_secret_ref VARCHAR(255);
