package com.previx.platform.extinguisher.application.port.out;

import com.previx.platform.extinguisher.domain.Sale;
import java.util.List;

public interface SaleStore {
    List<Sale> findAll();
    default List<Sale> findByCustomerId(long customerId) {
        return findAll().stream().filter(sale -> sale.customer().id().equals(customerId)).toList();
    }
    Sale save(Sale sale);
    boolean existsByCustomerId(long customerId);
}
