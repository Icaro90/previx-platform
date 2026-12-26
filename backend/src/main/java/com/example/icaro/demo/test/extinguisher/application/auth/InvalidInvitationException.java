package com.example.icaro.demo.test.extinguisher.application.auth;

public final class InvalidInvitationException extends RuntimeException {
    public InvalidInvitationException() { super("Convite inválido ou expirado."); }
}
