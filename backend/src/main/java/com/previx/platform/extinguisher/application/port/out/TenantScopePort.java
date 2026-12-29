package com.previx.platform.extinguisher.application.port.out;

import com.previx.platform.extinguisher.domain.ProviderId;

/** Resolves the authenticated actor's current tenant scope at request time. */
public interface TenantScopePort {
    TenantScope currentScope();

    record TenantScope(String username, boolean admin, ProviderId providerId, Long customerId) {
        public TenantScope {
            if (providerId == null) throw new IllegalArgumentException("Provider scope is required");
        }

        public static TenantScope admin(String username, ProviderId providerId) {
            return new TenantScope(username, true, providerId, null);
        }
    }
}
