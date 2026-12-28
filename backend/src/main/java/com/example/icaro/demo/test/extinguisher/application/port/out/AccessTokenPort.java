package com.example.icaro.demo.test.extinguisher.application.port.out;

public interface AccessTokenPort {
    IssuedAccessToken issue(String username, String role, Long accountId, int credentialVersion,
                            boolean passwordChangeOnly);

    record IssuedAccessToken(String value, long expiresInSeconds) {}
}
