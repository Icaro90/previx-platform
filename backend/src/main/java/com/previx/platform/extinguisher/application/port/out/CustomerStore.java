package com.previx.platform.extinguisher.application.port.out;

import com.previx.platform.extinguisher.domain.Customer;
import java.util.List;
import java.util.Optional;

public interface CustomerStore {
    List<Customer> findAll(long providerId);
    long countActive(long providerId);
    Optional<Customer> findById(long id, long providerId);
    Customer save(Customer customer, long providerId);
    void deleteById(long id, long providerId);
    boolean hasExtinguishers(long customerId);
    boolean hasSales(long customerId);
}
