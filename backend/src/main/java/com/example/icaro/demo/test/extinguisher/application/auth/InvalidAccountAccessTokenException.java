package com.example.icaro.demo.test.extinguisher.application.auth;

public final class InvalidAccountAccessTokenException extends RuntimeException {
    public InvalidAccountAccessTokenException() { super("Link inválido, expirado ou já utilizado."); }
}
