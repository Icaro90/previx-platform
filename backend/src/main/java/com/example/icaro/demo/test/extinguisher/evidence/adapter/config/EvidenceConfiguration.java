package com.example.icaro.demo.test.extinguisher.evidence.adapter.config;

import com.example.icaro.demo.test.extinguisher.application.port.out.TenantScopePort;
import com.example.icaro.demo.test.extinguisher.evidence.application.EvidenceApplicationService;
import com.example.icaro.demo.test.extinguisher.evidence.application.port.EvidenceBinaryStorePort;
import com.example.icaro.demo.test.extinguisher.evidence.application.port.EvidenceCatalogPort;
import com.example.icaro.demo.test.extinguisher.evidence.application.port.EvidenceStorageReadinessPort;
import com.example.icaro.demo.test.extinguisher.evidence.application.port.ServiceOrderItemOwnershipPort;
import com.example.icaro.demo.test.extinguisher.evidence.domain.EvidenceStorageUnavailableException;
import com.example.icaro.demo.test.extinguisher.evidence.domain.EvidenceType;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EvidenceConfiguration {
    @Bean
    EvidenceApplicationService evidenceApplicationService(EvidenceCatalogPort catalog,
            EvidenceBinaryStorePort binaries, EvidenceStorageReadinessPort readiness,
            ServiceOrderItemOwnershipPort itemOwnership, TenantScopePort tenantScope,
            @Value("${app.evidence.max-file-size-bytes:10485760}") long maxFileBytes) {
        return new EvidenceApplicationService(catalog, binaries, readiness, itemOwnership, tenantScope, maxFileBytes);
    }

    @Bean
    @ConditionalOnMissingBean(EvidenceStorageReadinessPort.class)
    EvidenceStorageReadinessPort unconfiguredEvidenceStorageReadiness() {
        return () -> false;
    }

    @Bean
    @ConditionalOnMissingBean(EvidenceBinaryStorePort.class)
    EvidenceBinaryStorePort unconfiguredEvidenceBinaryStore() {
        return new EvidenceBinaryStorePort() {
            @Override
            public void put(String storageKey, EvidenceType type, byte[] content) {
                throw new EvidenceStorageUnavailableException();
            }

            @Override
            public Optional<byte[]> get(String storageKey) {
                throw new EvidenceStorageUnavailableException();
            }
        };
    }
}
