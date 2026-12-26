package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity;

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
    @Column(nullable = false, unique = true, length = 64)
    private String codeHash;
    @Column(nullable = false)
    private Instant expiresAt;
    private Instant consumedAt;

    protected InvitationJpaEntity() {}
    public InvitationJpaEntity(String username, String codeHash, Instant expiresAt) {
        this.username = username;
        this.codeHash = codeHash;
        this.expiresAt = expiresAt;
    }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getConsumedAt() { return consumedAt; }
    public void consume(Instant now) { this.consumedAt = now; }
}
