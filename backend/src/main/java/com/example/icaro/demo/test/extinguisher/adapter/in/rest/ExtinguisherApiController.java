package com.example.icaro.demo.test.extinguisher.adapter.in.rest;

import static com.example.icaro.demo.test.extinguisher.application.dto.MvpData.*;
import com.example.icaro.demo.test.extinguisher.domain.ServiceType;
import com.example.icaro.demo.test.extinguisher.domain.ExecutionMode;

import com.example.icaro.demo.test.extinguisher.application.port.in.MvpUseCases;
import com.example.icaro.demo.test.extinguisher.application.port.in.AccountAccessUseCases;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ExtinguisherApiController {
    private final MvpUseCases useCases;
    private final AccountAccessUseCases accountAccess;

    public ExtinguisherApiController(MvpUseCases useCases, AccountAccessUseCases accountAccess) {
        this.useCases = useCases;
        this.accountAccess = accountAccess;
    }

    @GetMapping("/customers")
    public List<CustomerView> customers() { return useCases.customers(); }

    @PostMapping("/customers")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public CustomerCreationResponse createCustomer(@Valid @RequestBody ApiDtos.CustomerCreateRequest request) {
        CustomerView customer = useCases.createCustomer(new MvpUseCases.CustomerInput(request.companyName(), request.document(),
                request.contactName(), request.phone(), request.email(), request.address()));
        var account = accountAccess.provisionForCustomer(customer.id(), request.username());
        return new CustomerCreationResponse(customer, new UserAccountSummary(account.userId(), account.username()),
                account.firstAccessToken());
    }

    @PutMapping("/customers/{id}")
    @Transactional
    public CustomerView updateCustomer(@PathVariable long id, @Valid @RequestBody ApiDtos.CustomerRequest request) {
        return useCases.updateCustomer(id, new MvpUseCases.CustomerInput(request.companyName(), request.document(),
                request.contactName(), request.phone(), request.email(), request.address()));
    }

    @PatchMapping("/customers/{id}/status")
    @Transactional
    public CustomerView setCustomerActive(@PathVariable long id,
                                          @Valid @RequestBody ApiDtos.CustomerStatusRequest request) {
        return useCases.setCustomerActive(id, request.active());
    }

    @DeleteMapping("/customers/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void deleteCustomer(@PathVariable long id) { useCases.deleteCustomer(id); }

    @GetMapping("/extinguishers")
    public List<ExtinguisherView> extinguishers(@RequestParam(required = false) Long customerId) {
        return useCases.extinguishers(customerId);
    }

    @PostMapping("/extinguishers")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public ExtinguisherView createExtinguisher(@Valid @RequestBody ApiDtos.ExtinguisherRequest request) {
        return useCases.createExtinguisher(extinguisherInput(request));
    }

    @PutMapping("/extinguishers/{id}")
    @Transactional
    public ExtinguisherView updateExtinguisher(@PathVariable long id,
                                               @Valid @RequestBody ApiDtos.ExtinguisherRequest request) {
        return useCases.updateExtinguisher(id, extinguisherInput(request));
    }

    @GetMapping("/extinguishers/{id}/history")
    public List<ServiceOrderView> history(@PathVariable long id) { return useCases.history(id); }

    @GetMapping("/service-orders")
    public List<ServiceOrderView> serviceOrders() { return useCases.serviceOrders(); }

    @PostMapping("/service-orders")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public ServiceOrderView createServiceOrder(@Valid @RequestBody ApiDtos.ServiceOrderRequest request) {
        return useCases.createServiceOrder(new MvpUseCases.ServiceOrderInput(request.customerId(), request.extinguisherId(),
                request.type() == null ? null : ServiceType.valueOf(request.type()),
                request.items() == null ? List.of() : request.items().stream()
                        .map(item -> new MvpUseCases.ServiceOrderItemInput(item.equipmentId(), item.activityType(),
                                item.executionMode() == null ? null : ExecutionMode.valueOf(item.executionMode())))
                        .toList(), request.scheduledDate(), request.technician(), request.notes()));
    }

    @PostMapping("/service-orders/{id}/complete")
    @Transactional
    public ServiceOrderView completeServiceOrder(@PathVariable long id,
                                                 @Valid @RequestBody ApiDtos.CompleteServiceOrderRequest request) {
        return useCases.completeServiceOrder(id, new MvpUseCases.CompleteServiceOrderInput(request.result(),
                request.completedAt(), request.nextInspectionDate(), request.nextRechargeDate(),
                request.outcome(), request.nextDate()));
    }

    @PostMapping("/service-orders/{id}/items/{itemId}/complete")
    @Transactional
    public ServiceOrderView completeServiceOrderItem(@PathVariable long id, @PathVariable long itemId,
                                                      @Valid @RequestBody ApiDtos.CompleteServiceOrderRequest request) {
        return useCases.completeServiceOrderItem(id, itemId, new MvpUseCases.CompleteServiceOrderInput(
                request.result(), request.completedAt(), request.nextInspectionDate(), request.nextRechargeDate(),
                request.outcome(), request.nextDate()));
    }

    @PostMapping("/service-orders/{id}/items/{itemId}/workflow-transitions")
    @Transactional
    public ServiceOrderView transitionServiceOrderItemWorkflow(@PathVariable long id, @PathVariable long itemId,
                                                                @Valid @RequestBody ApiDtos.WorkflowTransitionRequest request) {
        return useCases.transitionServiceOrderItemWorkflow(id, itemId, new MvpUseCases.WorkflowTransitionInput(
                request.targetStage(), request.responsibleName(), request.note()));
    }

    @GetMapping("/sales")
    public List<SaleView> sales() { return useCases.sales(); }

    @PostMapping("/sales")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public SaleView createSale(@Valid @RequestBody ApiDtos.SaleRequest request) {
        return useCases.createSale(new MvpUseCases.SaleInput(request.customerId(), request.equipmentType(),
                request.quantity(), request.unitPrice(), request.saleDate(), request.notes()));
    }

    @GetMapping("/dashboard")
    public DashboardView dashboard() { return useCases.dashboard(); }

    private MvpUseCases.ExtinguisherInput extinguisherInput(ApiDtos.ExtinguisherRequest request) {
        return new MvpUseCases.ExtinguisherInput(request.serialNumber(), request.equipmentType(), request.capacityKg(),
                request.manufacturer(), request.customerId(), request.location(), request.nextInspectionDate(),
                request.nextRechargeDate());
    }

    public record UserAccountSummary(long id, String username) {}
    public record CustomerCreationResponse(CustomerView customer, UserAccountSummary userAccount,
                                           AccountAccessUseCases.IssuedCredential firstAccessToken) {}
}
