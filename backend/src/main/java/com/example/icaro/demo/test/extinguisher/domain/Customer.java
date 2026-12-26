package com.example.icaro.demo.test.extinguisher.domain;

public record Customer(Long id, String companyName, String document, String contactName,
                       String phone, String email, String address, boolean active) {
    public Customer withActive(boolean value) {
        return new Customer(id, companyName, document, contactName, phone, email, address, value);
    }
}
