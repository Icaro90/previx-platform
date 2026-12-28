package com.example.icaro.demo.test.extinguisher.adapter.out.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.icaro.demo.test.extinguisher.adapter.config.AuthSettings;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

class JwtAccessTokenAdapterTest {
    private static final String SECRET = "test-secret-that-is-long-enough-for-hs256";

    @Test
    void issuesHs256TokenWithExistingIssuerSubjectRoleAndConfiguredExpiry() {
        JwtEncoder encoder = encoder(SECRET);
        JwtDecoder decoder = decoder(SECRET);
        long lifetime = 900;
        JwtAccessTokenAdapter adapter = new JwtAccessTokenAdapter(encoder,
                new AuthSettings("admin", "password", SECRET, lifetime));
        Instant beforeIssue = Instant.now();

        var issued = adapter.issue("operator-a", "ADMIN", null, 0, false);
        var jwt = decoder.decode(issued.value());

        assertEquals("brasa", jwt.getClaimAsString("iss"));
        assertEquals("operator-a", jwt.getSubject());
        assertEquals("ADMIN", jwt.getClaimAsString("role"));
        assertEquals("HS256", jwt.getHeaders().get("alg"));
        assertEquals(lifetime, issued.expiresInSeconds());
        assertEquals(lifetime, jwt.getExpiresAt().getEpochSecond() - jwt.getIssuedAt().getEpochSecond());
        if (jwt.getIssuedAt().isBefore(beforeIssue.minusSeconds(1))) {
            throw new AssertionError("JWT issuedAt predates the invocation");
        }
    }

    @Test
    void decoderRejectsTokenSignedWithDifferentSecret() {
        var token = new JwtAccessTokenAdapter(encoder(SECRET),
                new AuthSettings("admin", "password", SECRET, 900)).issue("operator-a", "USER", 4L, 2, false);
        assertThrows(JwtException.class, () -> decoder("different-test-secret-long-enough-hs256").decode(token.value()));
    }

    @Test
    void decoderRejectsExpiredToken() {
        Instant expiredAt = Instant.now().minusSeconds(600);
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer("brasa").subject("operator-a")
                .claim("role", "USER").issuedAt(expiredAt.minusSeconds(60)).expiresAt(expiredAt).build();
        String token = encoder(SECRET).encode(JwtEncoderParameters.from(claims)).getTokenValue();

        assertThrows(JwtException.class, () -> decoder(SECRET).decode(token));
    }

    private JwtEncoder encoder(String secret) {
        return NimbusJwtEncoder.withSecretKey(key(secret)).algorithm(MacAlgorithm.HS256).build();
    }

    private JwtDecoder decoder(String secret) {
        return NimbusJwtDecoder.withSecretKey(key(secret)).macAlgorithm(MacAlgorithm.HS256).build();
    }

    private SecretKeySpec key(String secret) {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }
}
