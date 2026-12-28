package com.previx.platform.extinguisher.application.port.out;

import com.previx.platform.extinguisher.domain.Customer;
import java.util.List;
import java.util.Optional;

public interface CustomerStore {
    List<Customer> findAll();
    long countActive();
    Optional<Customer> findById(long id);
    Customer save(Customer customer);
    void deleteById(long id);
    boolean hasExtinguishers(long customerId);
    boolean hasSales(long customerId);
}
