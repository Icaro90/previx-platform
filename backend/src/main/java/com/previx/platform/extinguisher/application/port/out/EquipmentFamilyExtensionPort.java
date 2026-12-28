package com.previx.platform.extinguisher.application.port.out;

import com.previx.platform.extinguisher.domain.EquipmentFamily;
import com.previx.platform.extinguisher.domain.EquipmentId;
import java.util.Map;
import java.util.Optional;

/** Family-specific persistence and validation boundary for the shared equipment registry. */
public interface EquipmentFamilyExtensionPort {
    EquipmentFamily family();

    Optional<Map<String, Object>> findDetails(EquipmentId equipmentId);

    void saveDetails(EquipmentId equipmentId, Map<String, Object> details);
}
