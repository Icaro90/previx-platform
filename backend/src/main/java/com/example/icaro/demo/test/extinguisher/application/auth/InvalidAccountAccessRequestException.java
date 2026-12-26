package com.example.icaro.demo.test.extinguisher.application.auth;

public final class InvalidAccountAccessRequestException extends RuntimeException {
    public InvalidAccountAccessRequestException() { super("Não foi possível processar esta solicitação."); }
}
