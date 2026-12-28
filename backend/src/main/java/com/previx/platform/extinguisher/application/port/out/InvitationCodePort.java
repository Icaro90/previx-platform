package com.previx.platform.extinguisher.application.port.out;

public interface InvitationCodePort {
    String generate();
    String hash(String rawCode);
}
