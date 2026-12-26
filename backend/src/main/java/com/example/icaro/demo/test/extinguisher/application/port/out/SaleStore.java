package com.example.icaro.demo.test.extinguisher.application.port.out;

import com.example.icaro.demo.test.extinguisher.domain.Sale;
import java.util.List;

public interface SaleStore {
    List<Sale> findAll();
    default List<Sale> findByCustomerId(long customerId) {
        return findAll().stream().filter(sale -> sale.customer().id().equals(customerId)).toList();
    }
    Sale save(Sale sale);
    boolean existsByCustomerId(long customerId);
}
