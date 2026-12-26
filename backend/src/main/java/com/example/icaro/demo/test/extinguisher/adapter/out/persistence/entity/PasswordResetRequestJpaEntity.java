package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "auth_password_reset_requests")
public class PasswordResetRequestJpaEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserAccountJpaEntity user;
    @Column(nullable = false)
    private Instant requestedAt;
    private Instant processedAt;

    protected PasswordResetRequestJpaEntity() {}
    public PasswordResetRequestJpaEntity(UserAccountJpaEntity user, Instant requestedAt) {
        this.user = user;
        this.requestedAt = requestedAt;
    }
    public Long getId() { return id; }
    public UserAccountJpaEntity getUser() { return user; }
    public Instant getRequestedAt() { return requestedAt; }
    public Instant getProcessedAt() { return processedAt; }
    public void markProcessed(Instant when) { processedAt = when; }
}
