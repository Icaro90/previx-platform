package com.previx.platform.extinguisher.application.port.out;

import java.util.Optional;

public interface AuthenticatedUserPort {
    Optional<AuthenticatedUser> authenticate(String username, String rawPassword);
    default AuthenticationResult authenticateResult(String username, String rawPassword) {
        return authenticate(username, rawPassword).map(AuthenticationResult::authenticated)
                .orElseGet(AuthenticationResult::invalid);
    }

    record AuthenticationResult(AuthenticatedUser user, boolean disabledCustomer) {
        public static AuthenticationResult invalid() { return new AuthenticationResult(null, false); }
        public static AuthenticationResult disabled() { return new AuthenticationResult(null, true); }
        public static AuthenticationResult authenticated(AuthenticatedUser user) { return new AuthenticationResult(user, false); }
    }

    record AuthenticatedUser(String username, String role, Long accountId, int credentialVersion,
                             boolean mustChangePassword) {}
}
