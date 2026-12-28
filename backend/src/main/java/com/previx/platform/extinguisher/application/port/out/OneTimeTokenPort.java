package com.previx.platform.extinguisher.application.port.out;

public interface OneTimeTokenPort {
    String generate();
    String hash(String rawToken);
}
