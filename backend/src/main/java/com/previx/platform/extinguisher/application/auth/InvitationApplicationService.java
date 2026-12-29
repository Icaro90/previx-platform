package com.previx.platform.extinguisher.application.auth;

import com.previx.platform.extinguisher.application.port.in.InvitationUseCases;
import com.previx.platform.extinguisher.application.port.out.InvitationCodePort;
import com.previx.platform.extinguisher.application.port.out.InvitationStore;
import com.previx.platform.extinguisher.application.port.out.PasswordHashPort;
import com.previx.platform.extinguisher.application.port.out.TenantScopePort;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

public final class InvitationApplicationService implements InvitationUseCases {
    private final InvitationStore invitations;
    private final InvitationCodePort codes;
    private final PasswordHashPort passwords;
    private final TenantScopePort tenantScope;

    public InvitationApplicationService(InvitationStore invitations, InvitationCodePort codes, PasswordHashPort passwords,
                                        TenantScopePort tenantScope) {
        this.invitations = invitations;
        this.codes = codes;
        this.passwords = passwords;
        this.tenantScope = tenantScope;
    }

    @Override
    public InvitationResult create(InvitationCommand command) {
        if (command == null || command.username() == null || command.username().isBlank()
                || command.username().trim().length() > 120) throw new InvalidInvitationException();
        String username = command.username().trim();
        Instant now = Instant.now();
        if (invitations.usernameAlreadyRegistered(username) || invitations.activeInvitationExists(username, now)) {
            throw new InvitationConflictException();
        }
        String code = codes.generate();
        Instant expiresAt = now.plus(24, ChronoUnit.HOURS);
        invitations.create(tenantScope.currentScope().providerId().value(), username, codes.hash(code), expiresAt);
        return new InvitationResult(code, username, expiresAt);
    }

    @Override
    public AcceptInvitationResult accept(AcceptInvitationCommand command) {
        if (command == null || command.invitationCode() == null || command.invitationCode().isBlank()
                || command.password() == null || command.password().length() < 12 || command.password().length() > 72) {
            throw new InvalidInvitationException();
        }
        String username = invitations.accept(codes.hash(command.invitationCode()), passwords.hash(command.password()), Instant.now())
                .orElseThrow(InvalidInvitationException::new);
        return new AcceptInvitationResult(username);
    }
}
