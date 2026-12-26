package com.example.icaro.demo.test.extinguisher.adapter.out.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OneTimeTokenAdapterTest {
    private final OneTimeTokenAdapter adapter = new OneTimeTokenAdapter();

    @Test
    void generatesOpaqueUrlSafeHighEntropyTokens() {
        String first = adapter.generate();
        String second = adapter.generate();

        assertEquals(43, first.length()); // 32 random bytes, base64url without padding.
        assertTrue(first.matches("[A-Za-z0-9_-]+"));
        assertNotEquals(first, second);
    }

    @Test
    void hashesRawTokenDeterministicallyWithoutReturningRawValue() {
        String rawToken = adapter.generate();

        String hash = adapter.hash(rawToken);

        assertEquals(hash, adapter.hash(rawToken));
        assertNotEquals(rawToken, hash);
        assertEquals(43, hash.length());
    }
}
