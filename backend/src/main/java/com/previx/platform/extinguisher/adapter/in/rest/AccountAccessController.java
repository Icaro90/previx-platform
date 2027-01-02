package com.previx.platform.extinguisher.adapter.in.rest;

import com.previx.platform.extinguisher.application.port.in.AccountAccessUseCases;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/auth")
public class AccountAccessController {
    private final AccountAccessUseCases accountAccess;

    public AccountAccessController(AccountAccessUseCases accountAccess) { this.accountAccess = accountAccess; }

    @PostMapping("/first-access/check")
    public ResponseEntity<FirstAccessCheckResponse> checkFirstAccess(@Valid @RequestBody FirstAccessCheckRequest request) {
        var status = accountAccess.checkFirstAccess(request.username());
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(new FirstAccessCheckResponse(status));
    }

    @PostMapping("/first-access/complete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void completeFirstAccess(@Valid @RequestBody CredentialCompletionRequest request) {
        accountAccess.completeFirstAccess(request.username(), request.password());
    }

    public record CredentialCompletionRequest(@NotBlank @Size(max = 120) String username,
                                              @NotBlank @Size(min = 12, max = 72) String password) {}
    public record FirstAccessCheckRequest(@NotBlank @Size(max = 120) String username) {}
    public record FirstAccessCheckResponse(AccountAccessUseCases.FirstAccessStatus status) {}
}
