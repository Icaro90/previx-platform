package com.example.icaro.demo.test.extinguisher.application.port.out;

import com.example.icaro.demo.test.extinguisher.domain.Sale;
import java.util.List;

public interface SaleStore {
    List<Sale> findAll();
    Sale save(Sale sale);
    boolean existsByCustomerId(long customerId);
}
