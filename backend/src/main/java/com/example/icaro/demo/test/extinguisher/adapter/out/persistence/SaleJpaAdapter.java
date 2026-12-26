package com.example.icaro.demo.test.extinguisher.adapter.out.persistence;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.SaleJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.CustomerJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.SaleJpaRepository;
import com.example.icaro.demo.test.extinguisher.domain.Sale;
import com.example.icaro.demo.test.extinguisher.application.port.out.SaleStore;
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
    public List<Sale> findAll() { return sales.findAllByOrderBySaleDateDesc().stream().map(JpaMapper::sale).toList(); }
    @Override @Transactional(readOnly = true)
    public List<Sale> findByCustomerId(long customerId) {
        return sales.findByCustomer_IdOrderBySaleDateDesc(customerId).stream().map(JpaMapper::sale).toList();
    }
    @Override
    public Sale save(Sale sale) {
        SaleJpaEntity entity = sale.id() == null ? new SaleJpaEntity()
                : sales.findById(sale.id()).orElseGet(SaleJpaEntity::new);
        entity.update(customers.getReferenceById(sale.customer().id()), sale.equipmentType(), sale.quantity(),
                sale.unitPrice(), sale.saleDate(), sale.notes());
        return JpaMapper.sale(sales.save(entity));
    }
    @Override @Transactional(readOnly = true)
    public boolean existsByCustomerId(long customerId) { return sales.existsByCustomer_Id(customerId); }
}
