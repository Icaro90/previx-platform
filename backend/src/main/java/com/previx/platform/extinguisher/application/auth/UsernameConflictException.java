package com.previx.platform.extinguisher.application.auth;

public final class UsernameConflictException extends RuntimeException {
    public UsernameConflictException() { super("Este nome de usuário já está em uso."); }
}
