package com.previx.platform.extinguisher.adapter.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ImportJsonConfiguration {
    @Bean
    ObjectMapper importObjectMapper() { return new ObjectMapper().registerModule(new JavaTimeModule()); }
}
