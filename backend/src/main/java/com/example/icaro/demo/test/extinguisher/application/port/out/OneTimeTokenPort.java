package com.example.icaro.demo.test.extinguisher.application.port.out;

public interface OneTimeTokenPort {
    String generate();
    String hash(String rawToken);
}
