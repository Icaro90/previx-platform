package com.example.icaro.demo.test.extinguisher.adapter.out.security;

import com.example.icaro.demo.test.extinguisher.application.port.out.PasswordHashPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public final class BCryptPasswordHashAdapter implements PasswordHashPort {
    private final PasswordEncoder encoder;
    public BCryptPasswordHashAdapter(PasswordEncoder encoder) { this.encoder = encoder; }
    @Override public String hash(String rawPassword) { return encoder.encode(rawPassword); }
}
