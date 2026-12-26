package com.example.icaro.demo.test.extinguisher.application.port.out;

import com.example.icaro.demo.test.extinguisher.domain.Equipment;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentId;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentStatus;
import java.util.List;
import java.util.Optional;

public interface EquipmentStore {
    List<Equipment> findAll(Long customerId, EquipmentFamily family, EquipmentStatus status);
    Optional<Equipment> findById(EquipmentId id);
    List<Equipment> findByIds(List<EquipmentId> ids);
    Equipment save(Equipment equipment);
}
