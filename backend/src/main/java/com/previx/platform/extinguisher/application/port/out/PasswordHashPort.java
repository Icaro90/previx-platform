package com.previx.platform.extinguisher.application.port.out;

public interface PasswordHashPort {
    String hash(String rawPassword);
}
