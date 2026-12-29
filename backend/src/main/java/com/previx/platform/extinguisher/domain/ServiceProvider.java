package com.previx.platform.extinguisher.domain;

/** A subscribing service provider that owns a customer portfolio. */
public record ServiceProvider(ProviderId id, String name) {
    public ServiceProvider {
        if (id == null) throw new IllegalArgumentException("Provider id is required");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Provider name is required");
    }
}
