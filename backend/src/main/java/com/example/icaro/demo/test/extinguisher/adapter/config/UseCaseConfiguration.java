package com.example.icaro.demo.test.extinguisher.adapter.config;

import com.example.icaro.demo.test.extinguisher.application.MvpApplicationService;
import com.example.icaro.demo.test.extinguisher.application.port.in.MvpUseCases;
import com.example.icaro.demo.test.extinguisher.application.port.out.CustomerStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.EquipmentGroupStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.EquipmentFamilyExtensionPort;
import com.example.icaro.demo.test.extinguisher.application.port.out.EquipmentStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.ExtinguisherStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.SaleStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.ServiceOrderStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.TenantScopePort;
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
