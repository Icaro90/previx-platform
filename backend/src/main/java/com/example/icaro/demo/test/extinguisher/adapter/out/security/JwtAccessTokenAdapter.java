package com.example.icaro.demo.test.extinguisher.adapter.out.security;

import com.example.icaro.demo.test.extinguisher.adapter.config.AuthSettings;
import com.example.icaro.demo.test.extinguisher.application.port.out.AccessTokenPort;
import java.time.Instant;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

@Component
public final class JwtAccessTokenAdapter implements AccessTokenPort {
    private final JwtEncoder encoder;
    private final long expirationSeconds;

    public JwtAccessTokenAdapter(JwtEncoder encoder, AuthSettings settings) {
        this.encoder = encoder;
        this.expirationSeconds = settings.expirationSeconds();
    }

    @Override
    public IssuedAccessToken issue(String username, String role, Long accountId, int credentialVersion,
                                   boolean passwordChangeOnly) {
        Instant issuedAt = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("brasa")
                .subject(username)
                .claim("role", role)
                .claim("access", passwordChangeOnly ? "PASSWORD_CHANGE" : "FULL")
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plusSeconds(expirationSeconds))
                .build();
        if (accountId != null) {
            claims = JwtClaimsSet.builder().issuer("brasa").subject(username).claim("role", role)
                    .claim("account_id", accountId).claim("credential_version", credentialVersion)
                    .claim("access", passwordChangeOnly ? "PASSWORD_CHANGE" : "FULL")
                    .issuedAt(issuedAt).expiresAt(issuedAt.plusSeconds(expirationSeconds)).build();
        }
        return new IssuedAccessToken(encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue(), expirationSeconds);
    }
}
