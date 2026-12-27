package com.example.icaro.demo.test.extinguisher.adapter.out.persistence;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.ExtinguisherJpaRepository;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.ServiceOrderItemJpaRepository;
import com.example.icaro.demo.test.extinguisher.application.dto.DuePortfolioData.DueDateSource;
import com.example.icaro.demo.test.extinguisher.application.port.out.DuePortfolioStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.TenantScopePort.TenantScope;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
public class DuePortfolioJpaAdapter implements DuePortfolioStore {
    private final ExtinguisherJpaRepository extinguishers;
    private final ServiceOrderItemJpaRepository serviceItems;

    public DuePortfolioJpaAdapter(ExtinguisherJpaRepository extinguishers,
                                  ServiceOrderItemJpaRepository serviceItems) {
        this.extinguishers = extinguishers;
        this.serviceItems = serviceItems;
    }

    @Override
    public List<DueDateSource> findVisible(TenantScope scope, Long customerId, EquipmentFamily family) {
        Long visibleCustomerId = scope.admin() ? customerId : scope.customerId();
        if (!scope.admin() && visibleCustomerId == null) return List.of();

        List<DueDateSource> result = new ArrayList<>();
        if (family == null || family == EquipmentFamily.EXTINGUISHER) {
            for (var row : extinguishers.findDueVisible(visibleCustomerId, EquipmentFamily.EXTINGUISHER)) {
                if (row.getNextInspectionDate() != null) result.add(new DueDateSource(row.getEquipmentId(),
                        row.getCustomerId(), row.getCustomerName(), EquipmentFamily.EXTINGUISHER,
                        row.getDisplayLabel(), row.getLocation(), "INSPECTION", row.getNextInspectionDate(),
                        null, "EXTINGUISHER.nextInspectionDate"));
                if (row.getNextRechargeDate() != null) result.add(new DueDateSource(row.getEquipmentId(),
                        row.getCustomerId(), row.getCustomerName(), EquipmentFamily.EXTINGUISHER,
                        row.getDisplayLabel(), row.getLocation(), "RECHARGE", row.getNextRechargeDate(),
                        null, "EXTINGUISHER.nextRechargeDate"));
            }
        }
        if (family == null || family != EquipmentFamily.EXTINGUISHER) {
            serviceItems.findLatestDueVisible(visibleCustomerId, family).forEach(row -> result.add(new DueDateSource(
                    row.getEquipmentId(), row.getCustomerId(), row.getCustomerName(), row.getFamily(),
                    row.getDisplayLabel(), row.getLocation(), row.getActivityType(), row.getDueDate(),
                    row.getOutcome() == null ? null : row.getOutcome().name(),
                    "SERVICE_ORDER_ITEM:" + row.getItemId())));
        }
        return result;
    }
}
