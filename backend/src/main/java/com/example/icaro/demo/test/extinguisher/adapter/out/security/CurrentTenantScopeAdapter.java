package com.example.icaro.demo.test.extinguisher.adapter.out.security;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.UserAccountJpaRepository;
import com.example.icaro.demo.test.extinguisher.application.port.out.TenantScopePort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Resolves USER ownership from the persisted account, never from request data or a JWT tenant claim. */
@Component
public final class CurrentTenantScopeAdapter implements TenantScopePort {
    private final UserAccountJpaRepository users;

    public CurrentTenantScopeAdapter(UserAccountJpaRepository users) {
        this.users = users;
    }

    @Override
    public TenantScope currentScope() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new AccessDeniedException("Autenticação necessária.");
        }
        String username = authentication.getName();
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        if (admin) return TenantScope.admin(username);

        String normalized = username.trim().toLowerCase(java.util.Locale.ROOT);
        return users.findTenantScopeByUsernameNormalized(normalized)
                .map(scope -> new TenantScope(username, false, scope.getCustomerId()))
                .orElseGet(() -> new TenantScope(username, false, null));
    }
}
