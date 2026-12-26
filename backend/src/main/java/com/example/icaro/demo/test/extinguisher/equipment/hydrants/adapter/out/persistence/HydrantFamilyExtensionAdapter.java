package com.example.icaro.demo.test.extinguisher.equipment.hydrants.adapter.out.persistence;

import com.example.icaro.demo.test.extinguisher.application.port.out.EquipmentFamilyExtensionPort;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentId;
import com.example.icaro.demo.test.extinguisher.equipment.hydrants.HydrantDetails;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class HydrantFamilyExtensionAdapter implements EquipmentFamilyExtensionPort {
    private final HydrantDetailsJpaRepository details;
    public HydrantFamilyExtensionAdapter(HydrantDetailsJpaRepository details) { this.details = details; }

    @Override public EquipmentFamily family() { return EquipmentFamily.HYDRANT; }

    @Override @Transactional(readOnly = true)
    public Optional<Map<String, Object>> findDetails(EquipmentId id) {
        return details.findById(id.value()).map(entity -> new HydrantDetails(entity.getPointNumber(),
                entity.getSystemReference(), entity.getCabinetDescription(), entity.getComponentsDescription()).toMap());
    }

    @Override
    public void saveDetails(EquipmentId id, Map<String, Object> values) {
        HydrantDetails value = HydrantDetails.from(values);
        details.save(new HydrantDetailsJpaEntity(id.value(), value.pointNumber(), value.systemReference(),
                value.cabinetDescription(), value.componentsDescription()));
    }
}
