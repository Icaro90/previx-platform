package com.previx.platform.extinguisher.application.auth;

public final class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() { super("Usuário ou senha inválidos."); }
}
