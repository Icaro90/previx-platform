package com.example.icaro.demo.test.extinguisher.application.auth;

import com.example.icaro.demo.test.extinguisher.application.port.in.LoginUseCase;
import com.example.icaro.demo.test.extinguisher.application.port.out.AccessTokenPort;
import com.example.icaro.demo.test.extinguisher.application.port.out.AuthenticatedUserPort;

public final class LoginApplicationService implements LoginUseCase {
    private final AuthenticatedUserPort credentials;
    private final AccessTokenPort accessTokens;

    public LoginApplicationService(AuthenticatedUserPort credentials, AccessTokenPort accessTokens) {
        this.credentials = credentials;
        this.accessTokens = accessTokens;
    }

    @Override
    public LoginResult login(LoginCommand command) {
        if (command == null || command.username() == null || command.password() == null) throw new InvalidCredentialsException();
        var user = credentials.authenticate(command.username(), command.password()).orElseThrow(InvalidCredentialsException::new);
        var token = accessTokens.issue(user.username(), user.role(), user.accountId(), user.credentialVersion(),
                user.mustChangePassword());
        return new LoginResult(token.value(), "Bearer", token.expiresInSeconds(), user.username(), user.role(),
                user.mustChangePassword());
    }
}
