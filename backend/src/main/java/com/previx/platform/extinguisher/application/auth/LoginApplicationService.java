package com.previx.platform.extinguisher.application.auth;

import com.previx.platform.extinguisher.application.port.in.LoginUseCase;
import com.previx.platform.extinguisher.application.port.out.AccessTokenPort;
import com.previx.platform.extinguisher.application.port.out.AuthenticatedUserPort;
import com.previx.platform.extinguisher.application.auth.DisabledCustomerAccountException;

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
        var authentication = credentials.authenticateResult(command.username(), command.password());
        if (authentication.disabledCustomer()) throw new DisabledCustomerAccountException();
        var user = authentication.user();
        if (user == null) throw new InvalidCredentialsException();
        var token = accessTokens.issue(user.username(), user.role(), user.accountId(), user.credentialVersion(),
                user.mustChangePassword());
        return new LoginResult(token.value(), "Bearer", token.expiresInSeconds(), user.username(), user.role(),
                user.mustChangePassword());
    }
}
