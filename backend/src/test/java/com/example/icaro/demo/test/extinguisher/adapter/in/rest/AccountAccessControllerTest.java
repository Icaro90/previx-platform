package com.example.icaro.demo.test.extinguisher.adapter.in.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.example.icaro.demo.test.extinguisher.application.port.in.AccountAccessUseCases;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

class AccountAccessControllerTest {
    @Test
    void firstAccessUsesUsernameAndPasswordAndReturnsNoContent() throws Exception {
        FakeAccountAccess useCases = new FakeAccountAccess();
        AccountAccessController controller = new AccountAccessController(useCases);
        controller.completeFirstAccess(new AccountAccessController.CredentialCompletionRequest("operator-a", "new-password-long"));

        assertEquals("operator-a:new-password-long", useCases.firstAccessCompletion);
        var method = AccountAccessController.class.getMethod("completeFirstAccess", AccountAccessController.CredentialCompletionRequest.class);
        assertEquals("/first-access/complete", method.getAnnotation(PostMapping.class).value()[0]);
        assertEquals(HttpStatus.NO_CONTENT, method.getAnnotation(ResponseStatus.class).value());
    }

    private static final class FakeAccountAccess implements AccountAccessUseCases {
        private String firstAccessCompletion;
        @Override public ProvisionedAccount provisionForCustomer(long customerId, String username) {
            return new ProvisionedAccount(1, username);
        }
        @Override public void completeFirstAccess(String username, String password) { firstAccessCompletion = username + ":" + password; }
        @Override public List<CustomerAccountAccess> customerAccounts() { return List.of(); }
        @Override public CustomerAccountAccess requirePasswordChangeForCustomer(long customerId) {
            return new CustomerAccountAccess(customerId, 1, "operator-a", false, true);
        }
        @Override public void completeRequiredPasswordChange(long accountId, int expectedCredentialVersion, String password) {}
    }
}
