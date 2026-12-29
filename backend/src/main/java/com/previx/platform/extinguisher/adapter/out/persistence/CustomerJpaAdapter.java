package com.previx.platform.extinguisher.adapter.out.persistence;

import com.previx.platform.extinguisher.adapter.out.persistence.entity.CustomerJpaEntity;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.CustomerJpaRepository;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.ExtinguisherJpaRepository;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.SaleJpaRepository;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.ServiceProviderJpaRepository;
import com.previx.platform.extinguisher.domain.Customer;
import com.previx.platform.extinguisher.application.port.out.CustomerStore;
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
    private final ServiceProviderJpaRepository providers;

    public CustomerJpaAdapter(CustomerJpaRepository customers, ExtinguisherJpaRepository extinguishers, SaleJpaRepository sales,
                              ServiceProviderJpaRepository providers) {
        this.customers = customers; this.extinguishers = extinguishers; this.sales = sales; this.providers = providers;
    }

    @Override @Transactional(readOnly = true)
    public List<Customer> findAll(long providerId) { return customers.findByProvider_IdOrderByCompanyNameAscIdAsc(providerId).stream().map(JpaMapper::customer).toList(); }
    @Override @Transactional(readOnly = true)
    public long countActive(long providerId) { return customers.countByActiveTrueAndProvider_Id(providerId); }
    @Override @Transactional(readOnly = true)
    public Optional<Customer> findById(long id, long providerId) { return customers.findByIdAndProvider_Id(id, providerId).map(JpaMapper::customer); }
    @Override
    public Customer save(Customer customer, long providerId) {
        CustomerJpaEntity entity = customer.id() == null ? new CustomerJpaEntity()
                : customers.findByIdAndProvider_Id(customer.id(), providerId).orElseThrow(() -> new IllegalArgumentException("Customer is outside the authenticated provider."));
        entity.setProvider(providers.getReferenceById(providerId));
        entity.update(customer.companyName(), customer.document(), customer.contactName(), customer.phone(),
                customer.email(), customer.address());
        entity.setActive(customer.active());
        return JpaMapper.customer(customers.save(entity));
    }
    @Override public void deleteById(long id, long providerId) { customers.findByIdAndProvider_Id(id, providerId).ifPresent(customers::delete); }
    @Override @Transactional(readOnly = true)
    public boolean hasExtinguishers(long customerId) { return extinguishers.existsByCustomer_Id(customerId); }
    @Override @Transactional(readOnly = true)
    public boolean hasSales(long customerId) { return sales.existsByCustomer_Id(customerId); }
}
