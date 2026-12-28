package com.example.icaro.demo.test.extinguisher.application.port.in;

public interface LoginUseCase {
    LoginResult login(LoginCommand command);

    record LoginCommand(String username, String password) {}
    record LoginResult(String accessToken, String tokenType, long expiresIn, String username, String role,
                       boolean mustChangePassword) {}
}
