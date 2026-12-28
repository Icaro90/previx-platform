package com.previx.platform.extinguisher.application.auth;

public final class InvalidInvitationException extends RuntimeException {
    public InvalidInvitationException() { super("Convite inválido ou expirado."); }
}
