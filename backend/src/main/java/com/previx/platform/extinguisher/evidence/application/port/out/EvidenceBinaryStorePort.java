package com.previx.platform.extinguisher.evidence.application.port.out;

import com.previx.platform.extinguisher.evidence.domain.EvidenceType;
import java.util.Optional;

public interface EvidenceBinaryStorePort {
    void put(String storageKey, EvidenceType type, byte[] content);
    Optional<byte[]> get(String storageKey);
}
