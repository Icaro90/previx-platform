package com.previx.platform.extinguisher.application.port.out;

import com.previx.platform.extinguisher.domain.Equipment;
import com.previx.platform.extinguisher.domain.EquipmentId;
import com.previx.platform.extinguisher.domain.EquipmentFamily;
import com.previx.platform.extinguisher.domain.EquipmentStatus;
import java.util.List;
import java.util.Optional;

public interface EquipmentStore {
    record Matches(List<Equipment> items, long total) {}

    Matches findPage(long providerId, Long customerId, EquipmentFamily family, EquipmentStatus status, String search, int page, int size);
    List<Equipment> findAll(long providerId, Long customerId, EquipmentFamily family, EquipmentStatus status);
    Optional<Equipment> findById(EquipmentId id, long providerId);
    List<Equipment> findByIds(List<EquipmentId> ids, long providerId);
    Equipment save(Equipment equipment, long providerId);
}
