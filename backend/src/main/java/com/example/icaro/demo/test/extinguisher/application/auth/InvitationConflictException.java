package com.example.icaro.demo.test.extinguisher.application.auth;

public final class InvitationConflictException extends RuntimeException {
    public InvitationConflictException() { super("Usuário já cadastrado ou com convite ativo."); }
}
