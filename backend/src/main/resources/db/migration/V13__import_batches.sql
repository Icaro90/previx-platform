CREATE TABLE import_batches (
    id VARCHAR(36) PRIMARY KEY,
    provider_id BIGINT NOT NULL,
    created_by VARCHAR(120) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    status VARCHAR(20) NOT NULL,
    payload TEXT NOT NULL,
    CONSTRAINT fk_import_batch_provider FOREIGN KEY (provider_id) REFERENCES service_providers(id)
);
CREATE INDEX idx_import_batches_provider_expiry ON import_batches(provider_id, expires_at);
