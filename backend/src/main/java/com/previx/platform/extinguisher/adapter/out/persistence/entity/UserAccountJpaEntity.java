package com.previx.platform.extinguisher.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "auth_users")
public class UserAccountJpaEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 120)
    private String usernameNormalized;
    @Column(nullable = false, length = 120)
    private String username;
    @Column(nullable = false, length = 100)
    private String passwordHash;
    @Column(nullable = false, length = 20)
    private String role;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", unique = true)
    private CustomerJpaEntity customer;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "provider_id", nullable = false)
    private ServiceProviderJpaEntity provider;
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean firstAccessPending;
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean mustChangePassword;
    @Column(nullable = false, columnDefinition = "integer default 0")
    private int credentialVersion;

    protected UserAccountJpaEntity() {}
    public UserAccountJpaEntity(String username, String passwordHash, String role) {
        this.username = username;
        this.usernameNormalized = username.toLowerCase(java.util.Locale.ROOT);
        this.passwordHash = passwordHash;
        this.role = role;
    }
    public UserAccountJpaEntity(String username, String passwordHash, String role, ServiceProviderJpaEntity provider) {
        this(username, passwordHash, role);
        this.provider = provider;
    }
    public UserAccountJpaEntity(String username, String passwordHash, String role, CustomerJpaEntity customer, boolean firstAccessPending) {
        this(username, passwordHash, role);
        this.customer = customer;
        this.provider = customer == null ? null : customer.getProvider();
        this.firstAccessPending = firstAccessPending;
    }
    public UserAccountJpaEntity(String username, String passwordHash, String role, ServiceProviderJpaEntity provider,
                                CustomerJpaEntity customer, boolean firstAccessPending) {
        this(username, passwordHash, role, provider);
        this.customer = customer;
        this.firstAccessPending = firstAccessPending;
    }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getRole() { return role; }
    public CustomerJpaEntity getCustomer() { return customer; }
    public ServiceProviderJpaEntity getProvider() { return provider; }
    public boolean isFirstAccessPending() { return firstAccessPending; }
    public boolean isMustChangePassword() { return mustChangePassword; }
    public int getCredentialVersion() { return credentialVersion; }
    public void configureBootstrap(ServiceProviderJpaEntity provider, String passwordHash) {
        this.provider = provider;
        this.customer = null;
        this.role = "ADMIN";
        this.passwordHash = passwordHash;
        this.firstAccessPending = false;
        this.mustChangePassword = false;
        this.credentialVersion++;
    }
    public void setUsername(String username) {
        this.username = username;
        this.usernameNormalized = username.trim().toLowerCase(java.util.Locale.ROOT);
    }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; this.credentialVersion++; }
    public void completeFirstAccess(String passwordHash) {
        this.passwordHash = passwordHash;
        this.firstAccessPending = false;
        this.mustChangePassword = false;
        this.credentialVersion++;
    }
    public void requirePasswordChange() {
        if (!mustChangePassword) {
            mustChangePassword = true;
            credentialVersion++;
        }
    }
    public void completeRequiredPasswordChange(String passwordHash) {
        this.passwordHash = passwordHash;
        this.mustChangePassword = false;
        this.credentialVersion++;
    }
}
