package com.previx.platform.extinguisher.evidence.adapter.config;

import com.previx.platform.extinguisher.application.port.out.TenantScopePort;
import com.previx.platform.extinguisher.evidence.application.EvidenceApplicationService;
import com.previx.platform.extinguisher.evidence.application.port.out.EvidenceBinaryStorePort;
import com.previx.platform.extinguisher.evidence.application.port.out.EvidenceCatalogPort;
import com.previx.platform.extinguisher.evidence.application.port.out.EvidenceStorageReadinessPort;
import com.previx.platform.extinguisher.evidence.application.port.out.ServiceOrderItemOwnershipPort;
import com.previx.platform.extinguisher.evidence.domain.EvidenceStorageUnavailableException;
import com.previx.platform.extinguisher.evidence.domain.EvidenceType;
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
