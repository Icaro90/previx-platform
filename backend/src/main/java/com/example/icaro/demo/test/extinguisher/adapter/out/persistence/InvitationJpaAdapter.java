package com.example.icaro.demo.test.extinguisher.adapter.out.persistence;

import com.example.icaro.demo.test.extinguisher.adapter.config.AuthSettings;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.InvitationJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.UserAccountJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.InvitationJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.UserAccountJpaRepository;
import com.example.icaro.demo.test.extinguisher.application.port.out.InvitationStore;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class InvitationJpaAdapter implements InvitationStore {
    private final InvitationJpaRepository invitations;
    private final UserAccountJpaRepository users;
    private final AuthSettings settings;

    public InvitationJpaAdapter(InvitationJpaRepository invitations, UserAccountJpaRepository users, AuthSettings settings) {
        this.invitations = invitations;
        this.users = users;
        this.settings = settings;
    }

    @Override
    public boolean usernameAlreadyRegistered(String username) {
        return settings.username().equalsIgnoreCase(username) || users.existsByUsernameNormalized(normalize(username));
    }

    @Override public boolean activeInvitationExists(String username, Instant now) { return invitations.existsActiveForUsername(username, now); }

    @Override
    public void create(String username, String codeHash, Instant expiresAt) {
        invitations.save(new InvitationJpaEntity(username, codeHash, expiresAt));
    }

    @Override
    @Transactional
    public Optional<String> accept(String codeHash, String passwordHash, Instant now) {
        var invitation = invitations.findByCodeHashForUpdate(codeHash).orElse(null);
        if (invitation == null || invitation.getConsumedAt() != null || !invitation.getExpiresAt().isAfter(now)) return Optional.empty();
        String usernameNormalized = normalize(invitation.getUsername());
        if (settings.username().equalsIgnoreCase(invitation.getUsername()) || users.existsByUsernameNormalized(usernameNormalized)) return Optional.empty();
        users.save(new UserAccountJpaEntity(invitation.getUsername(), passwordHash, "USER"));
        invitation.consume(now);
        invitations.save(invitation);
        return Optional.of(invitation.getUsername());
    }

    private String normalize(String username) { return username.trim().toLowerCase(Locale.ROOT); }
}
