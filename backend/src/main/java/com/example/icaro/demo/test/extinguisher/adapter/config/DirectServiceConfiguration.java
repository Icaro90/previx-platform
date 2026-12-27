package com.example.icaro.demo.test.extinguisher.adapter.config;

import com.example.icaro.demo.test.extinguisher.application.DirectServiceApplicationService;
import com.example.icaro.demo.test.extinguisher.application.port.in.DirectServiceUseCase;
import com.example.icaro.demo.test.extinguisher.application.port.in.MvpUseCases;
import com.example.icaro.demo.test.extinguisher.application.port.out.DirectServiceStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.TenantScopePort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
public class DirectServiceConfiguration {
    @Bean
    DirectServiceUseCase directService(MvpUseCases orders, TenantScopePort scope, DirectServiceStore registrations,
                                       PlatformTransactionManager manager) {
        var service = new DirectServiceApplicationService(orders, scope, registrations);
        var transaction = new TransactionTemplate(manager);
        return command -> {
            try {
                return transaction.execute(status -> service.register(command));
            } catch (DataIntegrityViolationException conflict) {
                // A concurrent winner may have committed since the lookup. Read only after rollback.
                return transaction.execute(status -> service.replay(command).orElseThrow(() -> conflict));
            }
        };
    }
}
