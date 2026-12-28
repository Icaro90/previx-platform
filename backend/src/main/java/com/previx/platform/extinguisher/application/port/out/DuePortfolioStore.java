package com.previx.platform.extinguisher.application.port.out;

import com.previx.platform.extinguisher.application.dto.DuePortfolioData.DueDateSource;
import com.previx.platform.extinguisher.domain.EquipmentFamily;
import com.previx.platform.extinguisher.application.port.out.TenantScopePort.TenantScope;
import java.util.List;

public interface DuePortfolioStore {
    List<DueDateSource> findVisible(TenantScope scope, Long customerId, EquipmentFamily family);
}
