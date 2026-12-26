package com.example.icaro.demo.test.extinguisher.application.port.out;

import java.time.Instant;
import java.util.Optional;

public interface InvitationStore {
    boolean usernameAlreadyRegistered(String username);
    boolean activeInvitationExists(String username, Instant now);
    void create(String username, String codeHash, Instant expiresAt);
    Optional<String> accept(String codeHash, String passwordHash, Instant now);
}
