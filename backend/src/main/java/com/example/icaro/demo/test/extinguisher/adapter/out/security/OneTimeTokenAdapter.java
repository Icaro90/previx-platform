package com.example.icaro.demo.test.extinguisher.adapter.out.security;

import com.example.icaro.demo.test.extinguisher.application.port.out.OneTimeTokenPort;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import org.springframework.stereotype.Component;

/** CSPRNG-backed, opaque tokens; the high-entropy raw value is only returned to its issuer once. */
@Component
public final class OneTimeTokenAdapter implements OneTimeTokenPort {
    private final SecureRandom random = new SecureRandom();

    @Override public String generate() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    @Override public String hash(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(rawToken.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 indisponível", impossible);
        }
    }
}
