package com.example.icaro.demo.test.extinguisher.adapter.in.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import com.example.icaro.demo.test.extinguisher.application.port.in.AccountAccessUseCases;
import com.example.icaro.demo.test.extinguisher.application.port.in.MvpUseCases;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

class ApiInputValidationSecurityTests {
    private static LocalValidatorFactoryBean validator;

    @BeforeAll
    static void initializeValidator() {
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
    }

    @AfterAll
    static void closeValidator() {
        validator.close();
    }

    @Test
    void invalidNestedServiceOrderItemIsRejectedBeforeUseCase() throws Exception {
        MvpUseCases useCases = mock(MvpUseCases.class);
        AccountAccessUseCases accountAccess = mock(AccountAccessUseCases.class);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new ExtinguisherApiController(useCases, accountAccess))
                .setValidator(validator)
                .setControllerAdvice(new ApiExceptionHandler())
                .build();

        var response = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .post("/api/service-orders")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId":1,"items":[{"equipmentId":0,"activityType":"invalid"}]}
                                """))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(400);
        assertThat(response.getContentAsString()).contains("items[0].equipmentId", "items[0].activityType");
        verifyNoInteractions(useCases);
    }
}
