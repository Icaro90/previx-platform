package com.previx.platform.extinguisher.application.port.out;

import com.previx.platform.extinguisher.domain.EquipmentGroup;
import java.util.List;
import java.util.Optional;

public interface EquipmentGroupStore {
    List<EquipmentGroup> findByCustomerId(long customerId);
    Optional<EquipmentGroup> findById(long id);
    EquipmentGroup save(EquipmentGroup group);
}
