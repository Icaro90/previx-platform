package com.example.icaro.demo.test.extinguisher.application.port.out;

import java.util.Optional;

public interface AuthenticatedUserPort {
    Optional<AuthenticatedUser> authenticate(String username, String rawPassword);

    record AuthenticatedUser(String username, String role, Long accountId, int credentialVersion,
                             boolean mustChangePassword) {}
}
