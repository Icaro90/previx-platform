package com.previx.platform.extinguisher.application.port.out;

public interface OperatorCredentialsPort {
    boolean usernameMatches(String username);
    boolean passwordMatches(String rawPassword);
    String configuredUsername();
}
