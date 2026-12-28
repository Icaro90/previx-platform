ALTER TABLE auth_invitations
    ALTER COLUMN token_hash RENAME TO code_hash;
