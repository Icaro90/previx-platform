package com.example.icaro.demo.test.extinguisher.application.port.out;

/** Resolves the authenticated actor's current tenant scope at request time. */
public interface TenantScopePort {
    TenantScope currentScope();

    record TenantScope(String username, boolean admin, Long customerId) {
        public TenantScope {
            if (admin) customerId = null;
        }

        public static TenantScope admin(String username) {
            return new TenantScope(username, true, null);
        }
    }
}
