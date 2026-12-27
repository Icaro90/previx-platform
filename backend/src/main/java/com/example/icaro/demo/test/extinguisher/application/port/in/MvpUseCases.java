package com.example.icaro.demo.test.extinguisher.application.port.in;

import com.example.icaro.demo.test.extinguisher.application.dto.MvpData.*;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentStatus;
import com.example.icaro.demo.test.extinguisher.domain.ExecutionMode;
import com.example.icaro.demo.test.extinguisher.domain.ServiceType;
import java.time.LocalDate;
import java.util.List;

/** Inbound application port used by the REST adapter. */
public interface MvpUseCases {
    List<CustomerView> customers();
    CustomerView createCustomer(CustomerInput input);
    CustomerView updateCustomer(long id, CustomerInput input);
    CustomerView setCustomerActive(long id, boolean active);
    void deleteCustomer(long id);

    List<ExtinguisherView> extinguishers(Long customerId);
    ExtinguisherView createExtinguisher(ExtinguisherInput input);
    ExtinguisherView updateExtinguisher(long id, ExtinguisherInput input);
    List<ServiceOrderView> history(long extinguisherId);

    List<ServiceOrderView> serviceOrders();
    ServiceOrderView createServiceOrder(ServiceOrderInput input);
    ServiceOrderView completeServiceOrder(long id, CompleteServiceOrderInput input);
    ServiceOrderView completeServiceOrderItem(long id, long itemId, CompleteServiceOrderInput input);
    ServiceOrderView transitionServiceOrderItemWorkflow(long id, long itemId, WorkflowTransitionInput input);

    List<EquipmentView> equipment(Long customerId, EquipmentFamily family, EquipmentStatus status);
    EquipmentPage equipmentPage(Long customerId, EquipmentFamily family, EquipmentStatus status,
                                String search, int page, int size);
    EquipmentView equipment(long id);
    EquipmentView createEquipment(EquipmentInput input);
    EquipmentView updateEquipment(long id, EquipmentInput input);
    List<EquipmentGroupView> equipmentGroups(long customerId);
    EquipmentGroupView createEquipmentGroup(EquipmentGroupInput input);
    EquipmentGroupView replaceEquipmentGroupMembers(long groupId, List<Long> equipmentIds);

    List<SaleView> sales();
    SaleView createSale(SaleInput input);
    DashboardView dashboard();

    record CustomerInput(String companyName, String document, String contactName, String phone, String email, String address) {}
    record ExtinguisherInput(String serialNumber, String equipmentType, java.math.BigDecimal capacityKg,
                             String manufacturer, long customerId, String location,
                             LocalDate nextInspectionDate, LocalDate nextRechargeDate) {}
    record ServiceOrderInput(Long customerId, Long extinguisherId, ServiceType type,
                             List<ServiceOrderItemInput> items, LocalDate scheduledDate,
                             String technician, String notes) {
        public ServiceOrderInput(long customerId, long extinguisherId, ServiceType type,
                                 LocalDate scheduledDate, String technician, String notes) {
            this(customerId, extinguisherId, type, List.of(), scheduledDate, technician, notes);
        }
    }
    record ServiceOrderItemInput(Long equipmentId, String activityType, ExecutionMode executionMode) {
        public ServiceOrderItemInput(Long equipmentId, String activityType) {
            this(equipmentId, activityType, null);
        }
    }
    record WorkflowTransitionInput(String targetStage, String responsibleName, String note) {}
    record CompleteServiceOrderInput(String result, LocalDate completedAt,
                                     LocalDate nextInspectionDate, LocalDate nextRechargeDate,
                                     String outcome, LocalDate nextDate) {
        public CompleteServiceOrderInput(String result, LocalDate completedAt,
                                         LocalDate nextInspectionDate, LocalDate nextRechargeDate) {
            this(result, completedAt, nextInspectionDate, nextRechargeDate, null, null);
        }
    }
    record EquipmentGroupInput(long customerId, String name, String kind, List<Long> equipmentIds) {}
    record EquipmentInput(long customerId, EquipmentFamily family, String displayLabel,
                          String locationDescription, java.util.Map<String, Object> details) {}
    record SaleInput(long customerId, String equipmentType, int quantity, java.math.BigDecimal unitPrice,
                     LocalDate saleDate, String notes) {}
}
