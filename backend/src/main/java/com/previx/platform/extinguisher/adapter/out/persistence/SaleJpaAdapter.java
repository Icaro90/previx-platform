package com.previx.platform.extinguisher.adapter.out.persistence;

import com.previx.platform.extinguisher.adapter.out.persistence.entity.SaleJpaEntity;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.CustomerJpaRepository;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.SaleJpaRepository;
import com.previx.platform.extinguisher.domain.Sale;
import com.previx.platform.extinguisher.application.port.out.SaleStore;
import java.util.List;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class SaleJpaAdapter implements SaleStore {
    private final SaleJpaRepository sales;
    private final CustomerJpaRepository customers;

    public SaleJpaAdapter(SaleJpaRepository sales, CustomerJpaRepository customers) {
        this.sales = sales; this.customers = customers;
    }

    @Override @Transactional(readOnly = true)
    public List<Sale> findAll(long providerId) { return sales.findByCustomer_Provider_IdOrderBySaleDateDesc(providerId).stream().map(JpaMapper::sale).toList(); }
    @Override @Transactional(readOnly = true)
    public List<Sale> findByCustomerId(long customerId, long providerId) {
        return sales.findByCustomer_IdAndCustomer_Provider_IdOrderBySaleDateDesc(customerId, providerId).stream().map(JpaMapper::sale).toList();
    }
    @Override
    public Sale save(Sale sale, long providerId) {
        SaleJpaEntity entity = sale.id() == null ? new SaleJpaEntity()
                : sales.findByIdAndCustomer_Provider_Id(sale.id(), providerId).orElseThrow(() -> new IllegalArgumentException("Sale is outside the authenticated provider."));
        var customer = customers.findByIdAndProvider_Id(sale.customer().id(), providerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer is outside the authenticated provider."));
        entity.update(customer, sale.equipmentType(), sale.quantity(),
                sale.unitPrice(), sale.saleDate(), sale.notes());
        return JpaMapper.sale(sales.save(entity));
    }
    @Override @Transactional(readOnly = true)
    public boolean existsByCustomerId(long customerId) { return sales.existsByCustomer_Id(customerId); }
}
