package com.previx.platform.extinguisher.application.port.out;

import com.previx.platform.extinguisher.domain.Sale;
import java.util.List;

public interface SaleStore {
    List<Sale> findAll(long providerId);
    List<Sale> findByCustomerId(long customerId, long providerId);
    Sale save(Sale sale, long providerId);
    boolean existsByCustomerId(long customerId);
}
