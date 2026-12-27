package com.example.icaro.demo.test.extinguisher.evidence.application;

import com.example.icaro.demo.test.extinguisher.application.port.out.TenantScopePort;
import com.example.icaro.demo.test.extinguisher.application.port.out.TenantScopePort.TenantScope;
import com.example.icaro.demo.test.extinguisher.evidence.application.port.EvidenceBinaryStorePort;
import com.example.icaro.demo.test.extinguisher.evidence.application.port.EvidenceCatalogPort;
import com.example.icaro.demo.test.extinguisher.evidence.application.port.EvidenceStorageReadinessPort;
import com.example.icaro.demo.test.extinguisher.evidence.application.port.ServiceOrderItemOwnershipPort;
import com.example.icaro.demo.test.extinguisher.evidence.domain.EvidenceMetadata;
import com.example.icaro.demo.test.extinguisher.evidence.domain.EvidenceNotFoundException;
import com.example.icaro.demo.test.extinguisher.evidence.domain.EvidenceStorageUnavailableException;
import com.example.icaro.demo.test.extinguisher.evidence.domain.EvidenceType;
import com.example.icaro.demo.test.extinguisher.evidence.domain.InvalidEvidenceException;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class EvidenceApplicationService {
    private static final long DEFAULT_MAX_FILE_BYTES = 10L * 1024 * 1024;

    private final EvidenceCatalogPort catalog;
    private final EvidenceBinaryStorePort binaries;
    private final EvidenceStorageReadinessPort readiness;
    private final ServiceOrderItemOwnershipPort itemOwnership;
    private final TenantScopePort tenantScope;
    private final long maxFileBytes;
    private final Clock clock;

    public EvidenceApplicationService(EvidenceCatalogPort catalog, EvidenceBinaryStorePort binaries,
                                      EvidenceStorageReadinessPort readiness,
                                      ServiceOrderItemOwnershipPort itemOwnership,
                                      TenantScopePort tenantScope,
                                      long maxFileBytes) {
        this(catalog, binaries, readiness, itemOwnership, tenantScope, maxFileBytes, Clock.systemUTC());
    }

    EvidenceApplicationService(EvidenceCatalogPort catalog, EvidenceBinaryStorePort binaries,
                               EvidenceStorageReadinessPort readiness,
                               ServiceOrderItemOwnershipPort itemOwnership, TenantScopePort tenantScope,
                               long maxFileBytes, Clock clock) {
        this.catalog = catalog;
        this.binaries = binaries;
        this.readiness = readiness;
        this.itemOwnership = itemOwnership;
        this.tenantScope = tenantScope;
        this.maxFileBytes = maxFileBytes > 0 ? maxFileBytes : DEFAULT_MAX_FILE_BYTES;
        this.clock = clock;
    }

    public Capability capability(Long orderId, Long itemId) {
        authorize(orderId, itemId);
        boolean available = readiness.ready();
        return new Capability(available, available ? null : "Armazenamento de anexos ainda não configurado.");
    }

    public List<EvidenceMetadata> list(Long orderId, Long itemId) {
        authorize(orderId, itemId);
        requireReady();
        return catalog.findByItemIdOrderByCreatedAt(itemId);
    }

    public EvidenceMetadata upload(Long orderId, Long itemId, String originalFileName,
                                   String description, byte[] content) {
        TenantScope scope = authorize(orderId, itemId);
        requireReady();
        if (content == null || content.length == 0) throw new InvalidEvidenceException("O arquivo está vazio.");
        if (content.length > maxFileBytes) {
            throw new InvalidEvidenceException("O arquivo excede o limite de " + maxFileBytes + " bytes.");
        }
        EvidenceType type = EvidenceType.detect(content);
        String safeName = safeFileName(originalFileName, type);
        String safeDescription = normalizeDescription(description);
        String storageKey = UUID.randomUUID().toString();
        binaries.put(storageKey, type, content);
        return catalog.save(new EvidenceMetadata(null, itemId, scope.username(), Instant.now(clock),
                safeDescription, type, content.length, safeName, storageKey));
    }

    public Download download(Long orderId, Long itemId, Long evidenceId) {
        authorize(orderId, itemId);
        requireReady();
        EvidenceMetadata metadata = catalog.findByIdAndItemId(evidenceId, itemId)
                .orElseThrow(EvidenceNotFoundException::new);
        byte[] content = binaries.get(metadata.storageKey()).orElseThrow(EvidenceNotFoundException::new);
        return new Download(metadata, content);
    }

    private TenantScope authorize(Long orderId, Long itemId) {
        TenantScope scope = tenantScope.currentScope();
        Long customerId = itemOwnership.findCustomerId(orderId, itemId).orElseThrow(EvidenceNotFoundException::new);
        if (!scope.admin() && (scope.customerId() == null || !scope.customerId().equals(customerId))) {
            throw new EvidenceNotFoundException();
        }
        return scope;
    }

    private void requireReady() {
        if (!readiness.ready()) throw new EvidenceStorageUnavailableException();
    }

    private String safeFileName(String original, EvidenceType type) {
        String candidate = original == null ? "evidence" : original.replace('\\', '/');
        int slash = candidate.lastIndexOf('/');
        if (slash >= 0) candidate = candidate.substring(slash + 1);
        candidate = candidate.replaceAll("[\\p{Cntrl}]", "").strip();
        if (candidate.isBlank()) candidate = "evidence" + type.extension();
        int dot = candidate.lastIndexOf('.');
        if (dot >= 0) candidate = candidate.substring(0, dot);
        if (candidate.isBlank()) candidate = "evidence";
        candidate = candidate + type.extension();
        if (candidate.length() > 255) candidate = candidate.substring(0, 255);
        return candidate;
    }

    private String normalizeDescription(String description) {
        if (description == null) return null;
        String normalized = description.replaceAll("[\\p{Cntrl}&&[^\\r\\n\\t]]", "").strip();
        if (normalized.length() > 1000) throw new InvalidEvidenceException("A descrição deve ter até 1000 caracteres.");
        return normalized.isBlank() ? null : normalized;
    }

    public record Capability(boolean uploadAvailable, String message) {}
    public record Download(EvidenceMetadata metadata, byte[] content) {}
}
