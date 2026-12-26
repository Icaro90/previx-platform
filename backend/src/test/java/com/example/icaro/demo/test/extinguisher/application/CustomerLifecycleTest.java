package com.example.icaro.demo.test.extinguisher.application;

import com.example.icaro.demo.test.extinguisher.domain.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.icaro.demo.test.extinguisher.application.port.out.CustomerStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.TenantScopePort;
import com.example.icaro.demo.test.extinguisher.application.port.out.ExtinguisherStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.SaleStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.ServiceOrderStore;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CustomerLifecycleTest {
    private CustomerStore customers;
    private ExtinguisherStore extinguishers;
    private ServiceOrderStore serviceOrders;
    private SaleStore sales;
    private MvpApplicationService service;

    @BeforeEach
    void setUp() {
        customers = mock(CustomerStore.class);
        extinguishers = mock(ExtinguisherStore.class);
        serviceOrders = mock(ServiceOrderStore.class);
        sales = mock(SaleStore.class);
        service = new MvpApplicationService(customers, extinguishers, serviceOrders, sales,
                null, null, List.of(), () -> TenantScopePort.TenantScope.admin("admin"));
        when(customers.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(extinguishers.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(serviceOrders.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(sales.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void newCustomersAreActive() {
        var created = service.createCustomer(new com.example.icaro.demo.test.extinguisher.application.port.in.MvpUseCases.CustomerInput(
                "Empresa", null, null, null, null, null));
        assertTrue(created.active());
    }

    @Test
    void editingCustomerPreservesInactiveState() {
        when(customers.findById(7)).thenReturn(Optional.of(customer(7, false)));
        var updated = service.updateCustomer(7,
                new com.example.icaro.demo.test.extinguisher.application.port.in.MvpUseCases.CustomerInput(
                        "Empresa Atualizada", null, null, null, null, null));
        assertFalse(updated.active());
        assertEquals("Empresa Atualizada", updated.companyName());
    }

    @Test
    void customerCanBeDeactivatedAndReactivated() {
        when(customers.findById(7)).thenReturn(Optional.of(customer(7, true)), Optional.of(customer(7, false)));
        assertFalse(service.setCustomerActive(7, false).active());
        assertTrue(service.setCustomerActive(7, true).active());
    }

    @Test
    void cannotCreateExtinguisherForInactiveCustomer() {
        when(customers.findById(7)).thenReturn(Optional.of(customer(7, false)));
        var input = new com.example.icaro.demo.test.extinguisher.application.port.in.MvpUseCases.ExtinguisherInput(
                "E-1", "ABC", BigDecimal.ONE, null, 7, null, null, null);
        assertThrows(BusinessConflictException.class, () -> service.createExtinguisher(input));
        verify(extinguishers, never()).save(any());
    }

    @Test
    void cannotCreateSaleForInactiveCustomer() {
        when(customers.findById(7)).thenReturn(Optional.of(customer(7, false)));
        var input = new com.example.icaro.demo.test.extinguisher.application.port.in.MvpUseCases.SaleInput(
                7, "ABC", 1, BigDecimal.ONE, LocalDate.now(), null);
        assertThrows(BusinessConflictException.class, () -> service.createSale(input));
        verify(sales, never()).save(any());
    }

    @Test
    void cannotCreateServiceOrderForInactiveCustomer() {
        when(customers.findById(7)).thenReturn(Optional.of(customer(7, false)));
        var input = new com.example.icaro.demo.test.extinguisher.application.port.in.MvpUseCases.ServiceOrderInput(
                7, 8, ServiceType.INSPECTION, null, null, null);
        assertThrows(BusinessConflictException.class, () -> service.createServiceOrder(input));
        verify(serviceOrders, never()).save(any());
    }

    @Test
    void canEditExtinguisherWhileKeepingItsInactiveCustomer() {
        Customer inactive = customer(7, false);
        Extinguisher current = extinguisher(inactive);
        when(extinguishers.findById(8)).thenReturn(Optional.of(current));
        when(customers.findById(7)).thenReturn(Optional.of(inactive));
        var input = new com.example.icaro.demo.test.extinguisher.application.port.in.MvpUseCases.ExtinguisherInput(
                "E-1-renamed", "ABC", BigDecimal.ONE, null, 7, null, null, null);
        var updated = service.updateExtinguisher(8, input);
        assertEquals("E-1-renamed", updated.serialNumber());
        assertEquals(7L, updated.customerId());
    }

    @Test
    void cannotReassignExtinguisherToInactiveCustomer() {
        when(extinguishers.findById(8)).thenReturn(Optional.of(extinguisher(customer(6, true))));
        when(customers.findById(7)).thenReturn(Optional.of(customer(7, false)));
        var input = new com.example.icaro.demo.test.extinguisher.application.port.in.MvpUseCases.ExtinguisherInput(
                "E-1", "ABC", BigDecimal.ONE, null, 7, null, null, null);
        assertThrows(BusinessConflictException.class, () -> service.updateExtinguisher(8, input));
        verify(extinguishers, never()).save(any());
    }

    @Test
    void canCompleteAnExistingOrderAfterCustomerIsInactivated() {
        Customer inactive = customer(7, false);
        Extinguisher equipment = extinguisher(inactive);
        ServiceOrder open = new ServiceOrder(9L, inactive, equipment, ServiceType.INSPECTION,
                ServiceOrderStatus.OPEN, LocalDate.now(), null, null, null, null, null);
        when(serviceOrders.findById(9)).thenReturn(Optional.of(open));
        when(extinguishers.findById(8)).thenReturn(Optional.of(equipment));
        var completed = service.completeServiceOrder(9,
                new com.example.icaro.demo.test.extinguisher.application.port.in.MvpUseCases.CompleteServiceOrderInput(
                        "Concluída", LocalDate.now(), null, null));
        assertEquals("COMPLETED", completed.status());
    }

    @Test
    void dashboardCountsOnlyActiveCustomers() {
        when(customers.findAll()).thenReturn(List.of(customer(7, true), customer(8, false)));
        when(extinguishers.findAll()).thenReturn(List.of());
        when(serviceOrders.findAll()).thenReturn(List.of());
        assertEquals(1, service.dashboard().customerCount());
    }

    private Customer customer(long id, boolean active) {
        return new Customer(id, "Empresa " + id, null, null, null, null, null, active);
    }

    private Extinguisher extinguisher(Customer customer) {
        return new Extinguisher(8L, "E-1", "ABC", BigDecimal.ONE, null, customer, null,
                ExtinguisherStatus.ACTIVE, null, null, null);
    }
}
