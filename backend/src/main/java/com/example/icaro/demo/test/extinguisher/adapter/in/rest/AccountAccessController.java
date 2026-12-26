package com.example.icaro.demo.test.extinguisher.adapter.in.rest;

import com.example.icaro.demo.test.extinguisher.application.port.in.AccountAccessUseCases;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AccountAccessController {
    private static final String GENERIC_RESET_MESSAGE = "Se a conta estiver habilitada, um administrador poderá processar a solicitação.";
    private final AccountAccessUseCases accountAccess;

    public AccountAccessController(AccountAccessUseCases accountAccess) { this.accountAccess = accountAccess; }

    @PostMapping("/first-access/complete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void completeFirstAccess(@Valid @RequestBody CredentialCompletionRequest request) {
        accountAccess.completeFirstAccess(request.token(), request.password());
    }

    @PostMapping("/password-reset/complete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void completePasswordReset(@Valid @RequestBody CredentialCompletionRequest request) {
        accountAccess.completePasswordReset(request.token(), request.password());
    }

    @PostMapping("/password-reset-requests")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, String> requestPasswordReset(@Valid @RequestBody PasswordResetRequest request) {
        accountAccess.requestPasswordReset(request.username());
        return Map.of("message", GENERIC_RESET_MESSAGE);
    }

    @GetMapping("/password-reset-requests")
    public List<AccountAccessUseCases.PendingPasswordReset> pendingPasswordResets() {
        return accountAccess.pendingPasswordResets();
    }

    @PostMapping("/password-reset-requests/{id}/token")
    public AccountAccessUseCases.IssuedCredential issuePasswordReset(@PathVariable long id) {
        return accountAccess.issuePasswordReset(id);
    }

    @GetMapping("/first-access-accounts")
    public List<AccountAccessUseCases.PendingFirstAccessAccount> pendingFirstAccessAccounts() {
        return accountAccess.pendingFirstAccessAccounts();
    }

    @PostMapping("/first-access-accounts/{id}/token")
    public AccountAccessUseCases.IssuedCredential issueFirstAccess(@PathVariable long id) {
        return accountAccess.issueFirstAccess(id);
    }

    public record CredentialCompletionRequest(@NotBlank @Size(max = 128) String token,
                                              @NotBlank @Size(min = 12, max = 72) String password) {}
    public record PasswordResetRequest(@NotBlank @Size(max = 120) String username) {}
}
