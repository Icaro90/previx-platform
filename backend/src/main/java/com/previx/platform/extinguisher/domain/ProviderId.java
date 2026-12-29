package com.previx.platform.extinguisher.domain;

/** Stable identity of a subscribing service provider. */
public record ProviderId(long value) {
    public ProviderId {
        if (value < 1) throw new IllegalArgumentException("ProviderId must be positive");
    }
}
