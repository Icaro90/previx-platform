package com.previx.platform.extinguisher.evidence.domain;

public final class EvidenceNotFoundException extends RuntimeException {
    public EvidenceNotFoundException() { super("Evidência não encontrada."); }
}
