package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "auth_access_tokens")
public class AccountAccessTokenJpaEntity {
    public enum TokenPurpose { FIRST_ACCESS, PASSWORD_RESET }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserAccountJpaEntity user;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private TokenPurpose purpose;
    @Column(nullable = false, unique = true, length = 64)
    private String tokenHash;
    @Column(nullable = false)
    private Instant expiresAt;
    @Column(nullable = false)
    private Instant createdAt;
    private Instant consumedAt;

    protected AccountAccessTokenJpaEntity() {}
    public AccountAccessTokenJpaEntity(UserAccountJpaEntity user, TokenPurpose purpose, String tokenHash,
                                       Instant expiresAt, Instant createdAt) {
        this.user = user;
        this.purpose = purpose;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
        this.createdAt = createdAt;
    }
    public UserAccountJpaEntity getUser() { return user; }
    public TokenPurpose getPurpose() { return purpose; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getConsumedAt() { return consumedAt; }
    public void consume(Instant instant) { consumedAt = instant; }
}
