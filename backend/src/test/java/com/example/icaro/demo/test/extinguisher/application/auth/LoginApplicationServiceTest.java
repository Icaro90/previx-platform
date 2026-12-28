package com.example.icaro.demo.test.extinguisher.application.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.icaro.demo.test.extinguisher.application.port.in.LoginUseCase.LoginCommand;
import com.example.icaro.demo.test.extinguisher.application.port.out.AccessTokenPort;
import com.example.icaro.demo.test.extinguisher.application.port.out.AuthenticatedUserPort;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class LoginApplicationServiceTest {
    @Test
    void validCredentialsReturnBearerAccessToken() {
        AuthenticatedUserPort credentials = (username, password) -> "operator".equals(username) && "correct-password".equals(password)
                ? Optional.of(new AuthenticatedUserPort.AuthenticatedUser("operator", "ADMIN", null, 0, false)) : Optional.empty();
        AccessTokenPort tokens = (username, role, accountId, version, passwordChangeOnly) ->
                new AccessTokenPort.IssuedAccessToken("signed-token", 3600);
        LoginApplicationService service = new LoginApplicationService(credentials, tokens);

        var result = service.login(new LoginCommand("operator", "correct-password"));

        assertEquals("signed-token", result.accessToken());
        assertEquals("Bearer", result.tokenType());
        assertEquals(3600, result.expiresIn());
        assertEquals("operator", result.username());
        assertEquals("ADMIN", result.role());
        assertEquals(false, result.mustChangePassword());
    }

    @Test
    void invalidCredentialsDoNotIssueToken() {
        AuthenticatedUserPort credentials = (username, password) -> Optional.empty();
        LoginApplicationService service = new LoginApplicationService(credentials,
                (username, role, accountId, version, passwordChangeOnly) -> {
                    throw new AssertionError("Token must not be issued for invalid credentials");
                });

        assertThrows(InvalidCredentialsException.class,
                () -> service.login(new LoginCommand("operator", "wrong-password")));
    }
}
