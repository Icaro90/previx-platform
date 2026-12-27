package com.example.icaro.demo.test.extinguisher.adapter.out.persistence;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.CustomerJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.CustomerJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.ExtinguisherJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.SaleJpaRepository;
import com.example.icaro.demo.test.extinguisher.domain.Customer;
import com.example.icaro.demo.test.extinguisher.application.port.out.CustomerStore;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class CustomerJpaAdapter implements CustomerStore {
    private final CustomerJpaRepository customers;
    private final ExtinguisherJpaRepository extinguishers;
    private final SaleJpaRepository sales;

    public CustomerJpaAdapter(CustomerJpaRepository customers, ExtinguisherJpaRepository extinguishers, SaleJpaRepository sales) {
        this.customers = customers; this.extinguishers = extinguishers; this.sales = sales;
    }

    @Override @Transactional(readOnly = true)
    public List<Customer> findAll() { return customers.findAll().stream().map(JpaMapper::customer).toList(); }
    @Override @Transactional(readOnly = true)
    public long countActive() { return customers.countByActiveTrue(); }
    @Override @Transactional(readOnly = true)
    public Optional<Customer> findById(long id) { return customers.findById(id).map(JpaMapper::customer); }
    @Override
    public Customer save(Customer customer) {
        CustomerJpaEntity entity = customer.id() == null ? new CustomerJpaEntity()
                : customers.findById(customer.id()).orElseGet(CustomerJpaEntity::new);
        entity.update(customer.companyName(), customer.document(), customer.contactName(), customer.phone(),
                customer.email(), customer.address());
        entity.setActive(customer.active());
        return JpaMapper.customer(customers.save(entity));
    }
    @Override public void deleteById(long id) { customers.deleteById(id); }
    @Override @Transactional(readOnly = true)
    public boolean hasExtinguishers(long customerId) { return extinguishers.existsByCustomer_Id(customerId); }
    @Override @Transactional(readOnly = true)
    public boolean hasSales(long customerId) { return sales.existsByCustomer_Id(customerId); }
}
