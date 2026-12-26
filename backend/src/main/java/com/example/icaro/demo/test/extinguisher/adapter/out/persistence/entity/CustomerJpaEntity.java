package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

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

    public CustomerJpaEntity() {}
    public Long getId() { return id; }
    public String getCompanyName() { return companyName; }
    public String getDocument() { return document; }
    public String getContactName() { return contactName; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public boolean isActive() { return active; }
    public void update(String companyName, String document, String contactName, String phone, String email, String address) {
        this.companyName = companyName; this.document = document; this.contactName = contactName;
        this.phone = phone; this.email = email; this.address = address;
    }
    public void setActive(boolean active) { this.active = active; }
}
