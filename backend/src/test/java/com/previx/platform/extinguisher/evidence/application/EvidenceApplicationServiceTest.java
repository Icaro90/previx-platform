package com.previx.platform.extinguisher.evidence.application;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.previx.platform.extinguisher.application.port.out.TenantScopePort;
import com.previx.platform.extinguisher.domain.ProviderId;
import com.previx.platform.extinguisher.evidence.adapter.in.rest.EvidenceExceptionHandler;
import com.previx.platform.extinguisher.evidence.adapter.in.rest.ServiceOrderEvidenceController;
import com.previx.platform.extinguisher.evidence.application.port.out.EvidenceBinaryStorePort;
import com.previx.platform.extinguisher.evidence.application.port.out.EvidenceCatalogPort;
import com.previx.platform.extinguisher.evidence.application.port.out.EvidenceStorageReadinessPort;
import com.previx.platform.extinguisher.evidence.application.port.out.ServiceOrderItemOwnershipPort;
import com.previx.platform.extinguisher.evidence.domain.EvidenceMetadata;
import com.previx.platform.extinguisher.evidence.domain.EvidenceNotFoundException;
import com.previx.platform.extinguisher.evidence.domain.EvidenceStorageUnavailableException;
import com.previx.platform.extinguisher.evidence.domain.EvidenceType;
import com.previx.platform.extinguisher.evidence.domain.InvalidEvidenceException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class EvidenceApplicationServiceTest {
    private static final byte[] PDF = "%PDF-1.7\n%%EOF".getBytes(java.nio.charset.StandardCharsets.US_ASCII);
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-27T12:00:00Z"), ZoneOffset.UTC);

    @Test
    void hidesEvidenceWhenItemBelongsToAnotherTenant() {
        Fixture fixture = new Fixture(7L, true, 1024);
        fixture.tenant = new TenantScopePort.TenantScope("other-company", false, new ProviderId(1), 8L);

        assertThrows(EvidenceNotFoundException.class, () -> fixture.service.capability(20L, 30L));
        assertEquals(0, fixture.catalog.entries.size());
    }

    @Test
    void returnsFailClosed503WhenStorageIsNotReady() {
        Fixture fixture = new Fixture(7L, false, 1024);

        EvidenceStorageUnavailableException error = assertThrows(EvidenceStorageUnavailableException.class,
                () -> fixture.service.upload(20L, 30L, "report.pdf", null, PDF));
        var response = new EvidenceExceptionHandler().storageUnavailable();

        assertEquals("EVIDENCE_STORAGE_UNAVAILABLE", error.getMessage());
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertEquals("EVIDENCE_STORAGE_UNAVAILABLE", response.getBody().get("code"));
        assertEquals(0, fixture.catalog.entries.size());
    }

    @Test
    void detectsOnlyPdfJpegAndPngContentAndEnforcesSize() {
        byte[] jpeg = {(byte) 0xff, (byte) 0xd8, (byte) 0xff, 1, 2, (byte) 0xff, (byte) 0xd9};
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10, 0, 0, 0, 0, 'I', 'E', 'N', 'D', 0, 0, 0, 0};
        assertEquals(EvidenceType.PDF, EvidenceType.detect(PDF));
        assertEquals(EvidenceType.JPEG, EvidenceType.detect(jpeg));
        assertEquals(EvidenceType.PNG, EvidenceType.detect(png));
        assertThrows(InvalidEvidenceException.class, () -> EvidenceType.detect("not a file".getBytes()));

        Fixture fixture = new Fixture(7L, true, 8);
        assertThrows(InvalidEvidenceException.class,
                () -> fixture.service.upload(20L, 30L, "report.pdf", null, PDF));
        assertEquals(0, fixture.catalog.entries.size());
    }

    @Test
    void authorizedUploadListsAndDownloadsWithSafeExtension() {
        Fixture fixture = new Fixture(7L, true, 1024);

        EvidenceMetadata created = fixture.service.upload(20L, 30L, "folder\\photo.exe", "  inspeção  ", PDF);
        List<EvidenceMetadata> listed = fixture.service.list(20L, 30L);
        EvidenceApplicationService.Download download = fixture.service.download(20L, 30L, created.id());

        assertEquals("photo.pdf", created.originalFileName());
        assertEquals("inspeção", created.description());
        assertEquals(1, listed.size());
        assertEquals(EvidenceType.PDF, listed.get(0).type());
        assertArrayEquals(PDF, download.content());
        assertEquals(created.id(), download.metadata().id());
    }

    private static final class Fixture {
        private TenantScopePort.TenantScope tenant = new TenantScopePort.TenantScope("tenant", false, new ProviderId(1), 7L);
        private final FakeCatalog catalog = new FakeCatalog();
        private final Map<String, byte[]> blobs = new HashMap<>();
        private final EvidenceApplicationService service;

        private Fixture(Long ownerCustomerId, boolean ready, long maxBytes) {
            EvidenceStorageReadinessPort readiness = () -> ready;
            EvidenceBinaryStorePort binaryStore = new EvidenceBinaryStorePort() {
                @Override public void put(String key, EvidenceType type, byte[] content) { blobs.put(key, content.clone()); }
                @Override public Optional<byte[]> get(String key) {
                    byte[] content = blobs.get(key);
                    return content == null ? Optional.empty() : Optional.of(content.clone());
                }
            };
            ServiceOrderItemOwnershipPort ownership = (orderId, itemId, providerId) -> providerId == 1
                    ? Optional.ofNullable(ownerCustomerId) : Optional.empty();
            TenantScopePort tenantScope = () -> tenant;
            service = new EvidenceApplicationService(catalog, binaryStore, readiness, ownership,
                    tenantScope, maxBytes, CLOCK);
        }
    }

    private static final class FakeCatalog implements EvidenceCatalogPort {
        private final List<EvidenceMetadata> entries = new ArrayList<>();
        private long nextId = 1;

        @Override public EvidenceMetadata save(EvidenceMetadata metadata) {
            EvidenceMetadata saved = new EvidenceMetadata(nextId++, metadata.itemId(), metadata.author(),
                    metadata.createdAt(), metadata.description(), metadata.type(), metadata.size(),
                    metadata.originalFileName(), metadata.storageKey());
            entries.add(saved);
            return saved;
        }

        @Override public List<EvidenceMetadata> findByItemIdOrderByCreatedAt(Long itemId) {
            return entries.stream().filter(item -> item.itemId().equals(itemId)).toList();
        }

        @Override public Optional<EvidenceMetadata> findByIdAndItemId(Long id, Long itemId) {
            return entries.stream().filter(item -> item.id().equals(id) && item.itemId().equals(itemId)).findFirst();
        }
    }
}
