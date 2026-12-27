package com.example.icaro.demo.test.extinguisher.evidence.adapter.config;

import jakarta.servlet.MultipartConfigElement;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EvidenceMultipartConfiguration {
    @Bean
    MultipartConfigElement evidenceMultipartConfig(
            @Value("${app.evidence.max-file-size-bytes:10485760}") long maxFileBytes) {
        long safeMax = Math.max(1L, maxFileBytes);
        return new MultipartConfigElement("", safeMax, safeMax + 1024 * 1024, 0);
    }
}
