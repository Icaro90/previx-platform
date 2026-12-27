package com.example.icaro.demo.test.extinguisher.adapter.out.persistence;

import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.ConfigurableEnvironment;

/** Fails before Hibernate can update a database unless the isolated testdata H2 URL is selected. */
@Configuration(proxyBeanMethods = false)
@Profile("testdata")
public class TestDataProfileGuardConfiguration {
    private static final String TEST_DATA_URL = "jdbc:h2:file:./data/previx-testdata";
    private static final String TEST_MEMORY_URL = "jdbc:h2:mem:previx-testdata-tests;DB_CLOSE_DELAY=-1";

    @Bean
    static BeanFactoryPostProcessor testDataDatabaseUrlGuard(ConfigurableEnvironment environment) {
        return beanFactory -> {
            String configuredUrl = environment.getProperty("spring.datasource.url");
            String expectedUrl = environment.acceptsProfiles(org.springframework.core.env.Profiles.of("test"))
                    ? TEST_MEMORY_URL : TEST_DATA_URL;
            if (!expectedUrl.equals(configuredUrl)) {
                throw new IllegalStateException(
                        "Perfil testdata recusado: spring.datasource.url deve ser exatamente " + expectedUrl
                                + ". Nenhum outro banco será atualizado por este perfil.");
            }
        };
    }
}
