package com.previx.platform.extinguisher.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "auth_invitations")
public class InvitationJpaEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120)
    private String username;
    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY, optional = false)
    @jakarta.persistence.JoinColumn(name = "provider_id", nullable = false)
    private ServiceProviderJpaEntity provider;
    @Column(nullable = false, unique = true, length = 64)
    private String codeHash;
    @Column(nullable = false)
    private Instant expiresAt;
    private Instant consumedAt;

    protected InvitationJpaEntity() {}
    public InvitationJpaEntity(String username, String codeHash, Instant expiresAt, ServiceProviderJpaEntity provider) {
        this.username = username;
        this.codeHash = codeHash;
        this.expiresAt = expiresAt;
        this.provider = provider;
    }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public ServiceProviderJpaEntity getProvider() { return provider; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getConsumedAt() { return consumedAt; }
    public void consume(Instant now) { this.consumedAt = now; }
}
