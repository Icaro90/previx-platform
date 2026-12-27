package com.example.icaro.demo.test.extinguisher.application.port.out;

import com.example.icaro.demo.test.extinguisher.application.dto.DuePortfolioData.DueDateSource;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import com.example.icaro.demo.test.extinguisher.application.port.out.TenantScopePort.TenantScope;
import java.util.List;

public interface DuePortfolioStore {
    List<DueDateSource> findVisible(TenantScope scope, Long customerId, EquipmentFamily family);
}
