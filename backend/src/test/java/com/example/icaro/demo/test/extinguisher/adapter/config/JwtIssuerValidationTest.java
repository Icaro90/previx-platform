package com.example.icaro.demo.test.extinguisher.adapter.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

class JwtIssuerValidationTest {
    private static final String SECRET = "test-only-shared-secret-with-32-bytes";

    private final SecurityConfiguration configuration = new SecurityConfiguration();
    private final AuthSettings settings = new AuthSettings("admin", "test-password", SECRET, 3600);
    private final JwtDecoder applicationDecoder = configuration.jwtDecoder(settings);
    private final JwtEncoder signer = NimbusJwtEncoder.withSecretKey(
                    new SecretKeySpec(SECRET.getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256"))
            .algorithm(MacAlgorithm.HS256)
            .build();

    @Test
    void decoderAcceptsExistingBrasaIssuerAndClaims() {
        var decoded = applicationDecoder.decode(token("brasa"));

        assertEquals("brasa", decoded.getClaimAsString("iss"));
        assertEquals("legacy-user", decoded.getSubject());
        assertEquals("ADMIN", decoded.getClaimAsString("role"));
    }

    @Test
    void decoderRejectsCorrectlySignedTokenFromDifferentIssuer() {
        assertThrows(JwtException.class, () -> applicationDecoder.decode(token("another-issuer")));
    }

    private String token(String issuer) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject("legacy-user")
                .claim("role", "ADMIN")
                .issuedAt(now.minusSeconds(1))
                .expiresAt(now.plusSeconds(60))
                .build();
        return signer.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }
}
