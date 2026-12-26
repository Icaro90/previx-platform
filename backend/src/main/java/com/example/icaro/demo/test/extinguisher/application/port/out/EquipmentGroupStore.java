package com.example.icaro.demo.test.extinguisher.application.port.out;

import com.example.icaro.demo.test.extinguisher.domain.EquipmentGroup;
import java.util.List;
import java.util.Optional;

public interface EquipmentGroupStore {
    List<EquipmentGroup> findByCustomerId(long customerId);
    Optional<EquipmentGroup> findById(long id);
    EquipmentGroup save(EquipmentGroup group);
}
