package com.example.icaro.demo.test.extinguisher.application.port.out;

public interface InvitationCodePort {
    String generate();
    String hash(String rawCode);
}
