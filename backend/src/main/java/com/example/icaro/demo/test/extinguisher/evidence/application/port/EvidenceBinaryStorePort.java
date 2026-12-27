package com.example.icaro.demo.test.extinguisher.evidence.application.port;

import com.example.icaro.demo.test.extinguisher.evidence.domain.EvidenceType;
import java.util.Optional;

public interface EvidenceBinaryStorePort {
    void put(String storageKey, EvidenceType type, byte[] content);
    Optional<byte[]> get(String storageKey);
}
