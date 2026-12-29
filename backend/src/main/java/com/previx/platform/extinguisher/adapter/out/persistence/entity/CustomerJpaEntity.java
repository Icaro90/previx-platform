package com.previx.platform.extinguisher.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
@Table(name = "customers")
public class CustomerJpaEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 180)
    private String companyName;
    @Column(length = 30)
    private String document;
    @Column(length = 120)
    private String contactName;
    @Column(length = 40)
    private String phone;
    @Column(length = 180)
    private String email;
    @Column(length = 300)
    private String address;
    @Column(nullable = false, columnDefinition = "boolean default true")
    private boolean active = true;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "provider_id", nullable = false)
    private ServiceProviderJpaEntity provider;

    public CustomerJpaEntity() {}
    public Long getId() { return id; }
    public String getCompanyName() { return companyName; }
    public String getDocument() { return document; }
    public String getContactName() { return contactName; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public boolean isActive() { return active; }
    public ServiceProviderJpaEntity getProvider() { return provider; }
    public void setProvider(ServiceProviderJpaEntity provider) { this.provider = provider; }
    public void update(String companyName, String document, String contactName, String phone, String email, String address) {
        this.companyName = companyName; this.document = document; this.contactName = contactName;
        this.phone = phone; this.email = email; this.address = address;
    }
    public void setActive(boolean active) { this.active = active; }
}
