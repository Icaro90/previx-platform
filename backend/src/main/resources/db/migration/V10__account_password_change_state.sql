ALTER TABLE auth_users
    ADD COLUMN must_change_password BOOLEAN DEFAULT FALSE NOT NULL;

ALTER TABLE auth_users
    ADD COLUMN credential_version INTEGER DEFAULT 0 NOT NULL;
