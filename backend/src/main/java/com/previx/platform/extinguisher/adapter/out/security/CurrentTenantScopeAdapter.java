package com.previx.platform.extinguisher.adapter.out.security;

import com.previx.platform.extinguisher.adapter.out.persistence.repository.UserAccountJpaRepository;
import com.previx.platform.extinguisher.application.port.out.TenantScopePort;
import com.previx.platform.extinguisher.domain.ProviderId;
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
        String normalized = username.trim().toLowerCase(java.util.Locale.ROOT);
        return users.findTenantScopeByUsernameNormalized(normalized)
                .filter(scope -> scope.getProviderId() != null && scope.getProviderId() > 0)
                .map(scope -> admin
                        ? TenantScope.admin(username, new ProviderId(scope.getProviderId()))
                        : new TenantScope(username, false, new ProviderId(scope.getProviderId()), scope.getCustomerId()))
                .orElseThrow(() -> new AccessDeniedException("Conta sem prestadora associada."));
    }
}
