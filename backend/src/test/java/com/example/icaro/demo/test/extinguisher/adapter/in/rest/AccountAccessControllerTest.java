package com.example.icaro.demo.test.extinguisher.adapter.in.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.example.icaro.demo.test.extinguisher.application.port.in.AccountAccessUseCases;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

class AccountAccessControllerTest {
    @Test
    void firstAccessAndResetCompletionOnlyDelegateCredentialChanges() throws Exception {
        FakeAccountAccess useCases = new FakeAccountAccess();
        AccountAccessController controller = new AccountAccessController(useCases);
        var firstAccessRequest = new AccountAccessController.CredentialCompletionRequest("first-token", "first-password-long");
        var resetRequest = new AccountAccessController.CredentialCompletionRequest("reset-token", "reset-password-long");

        controller.completeFirstAccess(firstAccessRequest);
        controller.completePasswordReset(resetRequest);

        assertEquals("first-token:first-password-long", useCases.firstAccessCompletion);
        assertEquals("reset-token:reset-password-long", useCases.resetCompletion);
        assertNotNull(AccountAccessController.class.getMethod("completeFirstAccess", AccountAccessController.CredentialCompletionRequest.class)
                .getAnnotation(ResponseStatus.class));
        assertEquals(HttpStatus.NO_CONTENT,
                AccountAccessController.class.getMethod("completePasswordReset", AccountAccessController.CredentialCompletionRequest.class)
                        .getAnnotation(ResponseStatus.class).value());
    }

    @Test
    void publicResetRequestReturnsFixedGenericMessageAndAdminEndpointsExposeNoTokenUntilIssued() throws Exception {
        FakeAccountAccess useCases = new FakeAccountAccess();
        AccountAccessController controller = new AccountAccessController(useCases);

        var response = controller.requestPasswordReset(new AccountAccessController.PasswordResetRequest("some-user"));
        assertEquals("some-user", useCases.requestedUsername);
        assertEquals("Se a conta estiver habilitada, um administrador poderá processar a solicitação.", response.get("message"));
        assertEquals(List.of(new AccountAccessUseCases.PendingPasswordReset(7, "some-user", "Empresa", Instant.EPOCH)),
                controller.pendingPasswordResets());
        assertEquals(List.of(new AccountAccessUseCases.PendingFirstAccessAccount(8, "new-user", "Empresa")),
                controller.pendingFirstAccessAccounts());
        assertEquals("issued-reset-token", controller.issuePasswordReset(7).token());
        assertEquals("issued-first-token", controller.issueFirstAccess(8).token());

        assertEquals("/first-access/complete", AccountAccessController.class
                .getMethod("completeFirstAccess", AccountAccessController.CredentialCompletionRequest.class)
                .getAnnotation(PostMapping.class).value()[0]);
        assertEquals("/password-reset/complete", AccountAccessController.class
                .getMethod("completePasswordReset", AccountAccessController.CredentialCompletionRequest.class)
                .getAnnotation(PostMapping.class).value()[0]);
        assertEquals("/password-reset-requests", AccountAccessController.class
                .getMethod("pendingPasswordResets").getAnnotation(GetMapping.class).value()[0]);
        assertEquals(HttpStatus.ACCEPTED, AccountAccessController.class
                .getMethod("requestPasswordReset", AccountAccessController.PasswordResetRequest.class)
                .getAnnotation(ResponseStatus.class).value());
    }

    private static final class FakeAccountAccess implements AccountAccessUseCases {
        private String firstAccessCompletion;
        private String resetCompletion;
        private String requestedUsername;
        @Override public ProvisionedAccount provisionForCustomer(long customerId, String username) {
            return new ProvisionedAccount(1, username, new IssuedCredential("initial", Instant.EPOCH));
        }
        @Override public void completeFirstAccess(String token, String password) { firstAccessCompletion = token + ":" + password; }
        @Override public void completePasswordReset(String token, String password) { resetCompletion = token + ":" + password; }
        @Override public void requestPasswordReset(String username) { requestedUsername = username; }
        @Override public List<PendingPasswordReset> pendingPasswordResets() {
            return List.of(new PendingPasswordReset(7, "some-user", "Empresa", Instant.EPOCH));
        }
        @Override public IssuedCredential issuePasswordReset(long requestId) {
            return new IssuedCredential("issued-reset-token", Instant.EPOCH);
        }
        @Override public List<PendingFirstAccessAccount> pendingFirstAccessAccounts() {
            return List.of(new PendingFirstAccessAccount(8, "new-user", "Empresa"));
        }
        @Override public IssuedCredential issueFirstAccess(long accountId) {
            return new IssuedCredential("issued-first-token", Instant.EPOCH);
        }
        @Override public List<CustomerAccountAccess> customerAccounts() { return List.of(); }
        @Override public CustomerAccountAccess requirePasswordChangeForCustomer(long customerId) {
            return new CustomerAccountAccess(customerId, 1, "some-user", false, true);
        }
        @Override public void completeRequiredPasswordChange(long accountId, int expectedCredentialVersion, String password) {}
    }
}
