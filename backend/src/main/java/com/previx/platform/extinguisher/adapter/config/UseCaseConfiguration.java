package com.previx.platform.extinguisher.adapter.config;

import com.previx.platform.extinguisher.application.MvpApplicationService;
import com.previx.platform.extinguisher.application.port.in.MvpUseCases;
import com.previx.platform.extinguisher.application.port.out.CustomerStore;
import com.previx.platform.extinguisher.application.port.out.EquipmentGroupStore;
import com.previx.platform.extinguisher.application.port.out.EquipmentFamilyExtensionPort;
import com.previx.platform.extinguisher.application.port.out.EquipmentStore;
import com.previx.platform.extinguisher.application.port.out.ExtinguisherStore;
import com.previx.platform.extinguisher.application.port.out.SaleStore;
import com.previx.platform.extinguisher.application.port.out.ServiceOrderStore;
import com.previx.platform.extinguisher.application.port.out.TenantScopePort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration
public class UseCaseConfiguration {
    @Bean
    public MvpUseCases mvpUseCases(CustomerStore customers, ExtinguisherStore extinguishers,
                                   ServiceOrderStore serviceOrders, SaleStore sales,
                                   EquipmentStore equipment, EquipmentGroupStore equipmentGroups,
                                   List<EquipmentFamilyExtensionPort> familyExtensions, TenantScopePort tenantScope) {
        return new MvpApplicationService(customers, extinguishers, serviceOrders, sales, equipment, equipmentGroups,
                familyExtensions, tenantScope);
    }
}
