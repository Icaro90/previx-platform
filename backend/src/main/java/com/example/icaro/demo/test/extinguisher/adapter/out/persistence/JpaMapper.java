package com.example.icaro.demo.test.extinguisher.adapter.out.persistence;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.CustomerJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.EquipmentGroupJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.EquipmentJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.ExtinguisherJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.SaleJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.ServiceOrderJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.ServiceOrderItemJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.ServiceOrderWorkflowEventJpaEntity;
import com.example.icaro.demo.test.extinguisher.domain.Customer;
import com.example.icaro.demo.test.extinguisher.domain.Equipment;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentGroup;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentId;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentStatus;
import com.example.icaro.demo.test.extinguisher.domain.Extinguisher;
import com.example.icaro.demo.test.extinguisher.domain.Sale;
import com.example.icaro.demo.test.extinguisher.domain.ServiceOrder;
import com.example.icaro.demo.test.extinguisher.domain.ServiceOrderItem;
import java.util.List;
import java.util.Map;

final class JpaMapper {
    private JpaMapper() {}

    static Customer customer(CustomerJpaEntity entity) {
        return new Customer(entity.getId(), entity.getCompanyName(), entity.getDocument(), entity.getContactName(),
                entity.getPhone(), entity.getEmail(), entity.getAddress(), entity.isActive());
    }

    static Extinguisher extinguisher(ExtinguisherJpaEntity entity) {
        EquipmentJpaEntity equipment = entity.getEquipment();
        return new Extinguisher(entity.getId(), entity.getSerialNumber(), entity.getEquipmentType(), entity.getCapacityKg(),
                entity.getManufacturer(), customer(equipment.getCustomer()), equipment.getLocationDescription(),
                equipment.getStatus().toExtinguisherStatus(),
                entity.getLastInspectionDate(), entity.getNextInspectionDate(), entity.getNextRechargeDate());
    }

    static Equipment equipment(EquipmentJpaEntity entity) {
        String label = entity.getDisplayLabel();
        if (entity.getFamily() == com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily.EXTINGUISHER
                && entity.getExtinguisherDetails() != null) {
            label = entity.getExtinguisherDetails().getSerialNumber();
        }
        return new Equipment(new EquipmentId(entity.getId()), customer(entity.getCustomer()), entity.getFamily(),
                entity.getLocationDescription(), entity.getStatus(), label);
    }

    static EquipmentGroup equipmentGroup(EquipmentGroupJpaEntity entity) {
        return new EquipmentGroup(entity.getId(), customer(entity.getCustomer()), entity.getName(), entity.getKind(),
                entity.getEquipmentIds().stream().map(EquipmentId::new).toList());
    }

    static ServiceOrder serviceOrder(ServiceOrderJpaEntity entity, List<ServiceOrderItemJpaEntity> itemEntities) {
        return serviceOrder(entity, itemEntities, Map.of());
    }

    static ServiceOrder serviceOrder(ServiceOrderJpaEntity entity, List<ServiceOrderItemJpaEntity> itemEntities,
                                     Map<Long, List<ServiceOrderWorkflowEventJpaEntity>> history) {
        List<ServiceOrderItem> items = itemEntities.stream().map(item -> new ServiceOrderItem(item.getId(),
                equipment(item.getEquipment()), item.getActivityType(), item.getStatus(), item.getOutcome(),
                item.getResult(), item.getCompletedAt(), item.getNextDate(), item.getExecutionMode(),
                item.getWorkflowStage(), history.getOrDefault(item.getId(), List.of()).stream()
                        .map(event -> new com.example.icaro.demo.test.extinguisher.domain.WorkflowTransitionEvent(
                                event.getId(), event.getFromStage(), event.getToStage(), event.getActor(),
                                event.getOccurredAt(), event.getResponsibleName(), event.getNote())).toList())).toList();
        Extinguisher legacyExtinguisher = entity.getExtinguisher() == null ? null : extinguisher(entity.getExtinguisher());
        return new ServiceOrder(entity.getId(), customer(entity.getCustomer()), legacyExtinguisher,
                entity.getType(), entity.getStatus(), entity.getScheduledDate(), entity.getTechnician(), entity.getNotes(),
                entity.getResult(), entity.getCreatedAt(), entity.getCompletedAt(), items);
    }

    static Sale sale(SaleJpaEntity entity) {
        return new Sale(entity.getId(), customer(entity.getCustomer()), entity.getEquipmentType(), entity.getQuantity(),
                entity.getUnitPrice(), entity.getSaleDate(), entity.getNotes());
    }
}
