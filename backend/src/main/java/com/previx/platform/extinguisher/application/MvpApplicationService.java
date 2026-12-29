package com.previx.platform.extinguisher.application;

import static com.previx.platform.extinguisher.application.dto.MvpData.*;
import static com.previx.platform.extinguisher.application.port.in.MvpUseCases.*;
import com.previx.platform.extinguisher.domain.*;
import static com.previx.platform.extinguisher.domain.CustomerContact.*;

import com.previx.platform.extinguisher.application.port.in.MvpUseCases;
import com.previx.platform.extinguisher.application.port.out.CustomerStore;
import com.previx.platform.extinguisher.application.port.out.EquipmentGroupStore;
import com.previx.platform.extinguisher.application.port.out.EquipmentFamilyExtensionPort;
import com.previx.platform.extinguisher.application.port.out.EquipmentStore;
import com.previx.platform.extinguisher.application.port.out.ExtinguisherStore;
import com.previx.platform.extinguisher.application.port.out.SaleStore;
import com.previx.platform.extinguisher.application.port.out.ServiceOrderStore;
import com.previx.platform.extinguisher.application.port.out.TenantScopePort;
import java.time.LocalDate;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Coordinates domain rules through output ports. This class has no Spring/JPA dependency. */
public final class MvpApplicationService implements MvpUseCases {
    private static final int DUE_SOON_DAYS = 30;

    private final CustomerStore customers;
    private final ExtinguisherStore extinguishers;
    private final ServiceOrderStore serviceOrders;
    private final SaleStore sales;
    private final EquipmentStore equipmentStore;
    private final EquipmentGroupStore equipmentGroupStore;
    private final TenantScopePort tenantScope;
    private final Map<EquipmentFamily, EquipmentFamilyExtensionPort> familyExtensions;

    public MvpApplicationService(CustomerStore customers, ExtinguisherStore extinguishers,
                                 ServiceOrderStore serviceOrders, SaleStore sales,
                                 EquipmentStore equipmentStore, EquipmentGroupStore equipmentGroupStore,
                                 List<EquipmentFamilyExtensionPort> familyExtensions, TenantScopePort tenantScope) {
        this.customers = customers;
        this.extinguishers = extinguishers;
        this.serviceOrders = serviceOrders;
        this.sales = sales;
        this.equipmentStore = equipmentStore;
        this.equipmentGroupStore = equipmentGroupStore;
        this.tenantScope = Objects.requireNonNull(tenantScope);
        this.familyExtensions = familyExtensions == null ? Map.of() : familyExtensions.stream()
                .collect(Collectors.toUnmodifiableMap(EquipmentFamilyExtensionPort::family, Function.identity()));
    }

    @Override
    public List<CustomerView> customers() {
        var current = scope();
        List<Customer> visible = current.admin() ? customers.findAll(current.providerId().value())
                : current.customerId() == null ? List.of() : List.of(requireCustomer(current.customerId()));
        return visible.stream().sorted(Comparator.comparing(Customer::companyName, String.CASE_INSENSITIVE_ORDER))
                .map(this::customerView).toList();
    }

    @Override
    public CustomerView createCustomer(CustomerInput input) {
        return customerView(customers.save(new Customer(null, input.companyName().trim(), cnpj(input.document()),
                clean(input.contactName()), phone(input.phone()), email(input.email()), clean(input.address()), true), scope().providerId().value()));
    }

    @Override
    public CustomerView updateCustomer(long id, CustomerInput input) {
        Customer current = requireCustomer(id);
        return customerView(customers.save(new Customer(current.id(), input.companyName().trim(), cnpj(input.document()),
                clean(input.contactName()), phone(input.phone()), email(input.email()), clean(input.address()), current.active()), scope().providerId().value()));
    }

    @Override
    public CustomerView setCustomerActive(long id, boolean active) {
        Customer current = requireCustomer(id);
        return customerView(customers.save(current.withActive(active), scope().providerId().value()));
    }

    @Override
    public void deleteCustomer(long id) {
        requireCustomer(id);
        boolean hasEquipment = equipmentStore != null && !equipmentStore.findAll(scope().providerId().value(), id, null, null).isEmpty();
        boolean hasEquipmentGroups = equipmentGroupStore != null && !equipmentGroupStore.findByCustomerId(id, scope().providerId().value()).isEmpty();
        if (customers.hasExtinguishers(id) || hasEquipment || hasEquipmentGroups || sales.existsByCustomerId(id)) {
            throw new BusinessConflictException("Este cliente possui equipamentos, grupos ou vendas vinculados e não pode ser excluído.");
        }
        customers.deleteById(id, scope().providerId().value());
    }

    @Override
    public List<ExtinguisherView> extinguishers(Long customerId) {
        Long scopedCustomerId = customerFilter(customerId);
        if (scopedCustomerId == null && !scope().admin()) return List.of();
        List<Extinguisher> result = scopedCustomerId == null ? extinguishers.findAll(scope().providerId().value())
                : extinguishers.findByCustomerId(scopedCustomerId, scope().providerId().value());
        return result.stream().map(this::extinguisherView).toList();
    }

    @Override
    public ExtinguisherView createExtinguisher(ExtinguisherInput input) {
        Customer customer = requireActiveCustomer(input.customerId());
        Extinguisher extinguisher = new Extinguisher(null, input.serialNumber().trim(), input.equipmentType().trim(),
                input.capacityKg(), clean(input.manufacturer()), customer, clean(input.location()), ExtinguisherStatus.ACTIVE,
                null, input.nextInspectionDate(), input.nextRechargeDate());
        return extinguisherView(extinguishers.save(extinguisher, scope().providerId().value()));
    }

    @Override
    public ExtinguisherView updateExtinguisher(long id, ExtinguisherInput input) {
        Extinguisher current = requireExtinguisher(id);
        Customer customer = requireCustomer(input.customerId());
        if (!customer.active() && !customer.id().equals(current.customer().id())) {
            throw new BusinessConflictException("Não é possível vincular um extintor a um cliente inativo.");
        }
        Extinguisher updated = new Extinguisher(current.id(), input.serialNumber().trim(), input.equipmentType().trim(),
                input.capacityKg(), clean(input.manufacturer()), customer, clean(input.location()),
                current.status(), current.lastInspectionDate(), input.nextInspectionDate(), input.nextRechargeDate());
        return extinguisherView(extinguishers.save(updated, scope().providerId().value()));
    }

    @Override
    public List<ServiceOrderView> serviceOrders() {
        return visibleOrders().stream().map(this::serviceOrderView).toList();
    }

    @Override
    public ServiceOrderView createServiceOrder(ServiceOrderInput input) {
        Customer customer = requireActiveCustomer(input.customerId());
        List<ServiceOrderItem> items = new ArrayList<>();
        Extinguisher legacyExtinguisher = null;
        if (input.items() != null && !input.items().isEmpty()) {
            List<Long> requestedIds = input.items().stream().map(ServiceOrderItemInput::equipmentId).toList();
            if (requestedIds.stream().anyMatch(Objects::isNull) || new HashSet<>(requestedIds).size() != requestedIds.size()) {
                throw new InvalidOperationException("A lista deve conter equipamentos válidos e sem repetição.");
            }
            List<EquipmentId> equipmentIds = requestedIds.stream().map(EquipmentId::new).toList();
            Map<Long, Equipment> byId = equipmentStore.findByIds(equipmentIds, scope().providerId().value()).stream()
                    .collect(Collectors.toMap(item -> item.id().value(), Function.identity()));
            if (byId.size() != requestedIds.size()) throw new NotFoundException("Um ou mais equipamentos não foram encontrados.");
            if (byId.values().stream().anyMatch(item -> !item.customer().id().equals(customer.id()))) {
                throw new NotFoundException("Um ou mais equipamentos não foram encontrados.");
            }
            for (ServiceOrderItemInput itemInput : input.items()) {
                Equipment equipment = byId.get(itemInput.equipmentId());
                if (equipment.family() == EquipmentFamily.EXTINGUISHER) {
                    serviceTypeForExtinguisher(itemInput.activityType());
                    Extinguisher extinguisher = requireExtinguisher(equipment.id().value());
                    Extinguisher inService = extinguishers.save(extinguisher.beginService(), scope().providerId().value());
                    equipment = new Equipment(equipment.id(), inService.customer(), equipment.family(), inService.location(),
                            EquipmentStatus.fromExtinguisherStatus(inService.status()), inService.serialNumber());
                    if (input.items().size() == 1) legacyExtinguisher = inService;
                }
                items.add(itemInput.executionMode() == null
                        ? new ServiceOrderItem(null, equipment, itemInput.activityType(), ServiceOrderStatus.OPEN, null, null)
                        : ServiceOrderItem.createWithWorkflow(null, equipment, itemInput.activityType(), itemInput.executionMode()));
            }
        } else {
            if (input.extinguisherId() == null || input.type() == null) {
                throw new InvalidOperationException("Informe ao menos um equipamento e o tipo de atividade.");
            }
            legacyExtinguisher = requireExtinguisher(input.extinguisherId());
            if (!legacyExtinguisher.customer().id().equals(customer.id())) {
                throw new NotFoundException("Extintor não encontrado.");
            }
            legacyExtinguisher = extinguishers.save(legacyExtinguisher.beginService(), scope().providerId().value());
            Equipment equipment = new Equipment(new EquipmentId(legacyExtinguisher.id()), legacyExtinguisher.customer(),
                    EquipmentFamily.EXTINGUISHER, legacyExtinguisher.location(),
                    EquipmentStatus.fromExtinguisherStatus(legacyExtinguisher.status()), legacyExtinguisher.serialNumber());
            items.add(new ServiceOrderItem(null, equipment, input.type(), ServiceOrderStatus.OPEN, null, null));
        }
        ServiceType legacyType = legacyExtinguisher != null && items.size() == 1
                ? serviceTypeForExtinguisher(items.get(0).activityType()) : null;
        ServiceOrder order = new ServiceOrder(null, customer, legacyExtinguisher, legacyType, ServiceOrderStatus.OPEN,
                input.scheduledDate(), clean(input.technician()), clean(input.notes()), null, null, null, items);
        return serviceOrderView(serviceOrders.save(order, scope().providerId().value()));
    }

    @Override
    public ServiceOrderView completeServiceOrder(long id, CompleteServiceOrderInput input) {
        ServiceOrder current = serviceOrders.findById(id, scope().providerId().value())
                .map(this::requireOrderAccess)
                .orElseThrow(() -> new NotFoundException("Ordem de serviço não encontrada."));
        if (current.items().size() > 1) {
            throw new BusinessConflictException("Conclua cada equipamento pela ação individual do item da ordem de serviço.");
        }
        LocalDate completedAt = input.completedAt() == null ? LocalDate.now() : input.completedAt();
        ServiceOrder completed = current.complete(input.result().trim(), itemOutcome(input.outcome()), completedAt,
                input.nextDate());
        Extinguisher updatedExtinguisher = recordExtinguisherItem(completed.items().get(0),
                input.nextInspectionDate(), input.nextRechargeDate());
        return serviceOrderView(serviceOrders.save(new ServiceOrder(completed.id(), completed.customer(),
                updatedExtinguisher, completed.type(), completed.status(), completed.scheduledDate(), completed.technician(),
                completed.notes(), completed.result(), completed.createdAt(), completed.completedAt(), completed.items()), scope().providerId().value()));
    }

    @Override
    public ServiceOrderView completeServiceOrderItem(long id, long itemId, CompleteServiceOrderInput input) {
        ServiceOrder current = serviceOrders.findById(id, scope().providerId().value())
                .map(this::requireOrderAccess)
                .orElseThrow(() -> new NotFoundException("Ordem de serviço não encontrada."));
        LocalDate completedAt = input.completedAt() == null ? LocalDate.now() : input.completedAt();
        if (input.outcome() == null || input.outcome().isBlank()) {
            throw new InvalidOperationException("Informe o resultado do teste ou serviço para este item.");
        }
        ServiceOrder completed = current.completeItem(itemId, input.result(), itemOutcome(input.outcome()),
                completedAt, input.nextDate());
        ServiceOrderItem target = completed.items().stream().filter(item -> Objects.equals(item.id(), itemId))
                .findFirst().orElseThrow();
        Extinguisher updatedExtinguisher = recordExtinguisherItem(target,
                input.nextInspectionDate(), input.nextRechargeDate());
        return serviceOrderView(serviceOrders.save(new ServiceOrder(completed.id(), completed.customer(),
                updatedExtinguisher == null ? completed.extinguisher() : updatedExtinguisher,
                completed.type(), completed.status(), completed.scheduledDate(), completed.technician(), completed.notes(),
                completed.result(), completed.createdAt(), completed.completedAt(), completed.items()), scope().providerId().value()));
    }

    @Override
    public ServiceOrderView transitionServiceOrderItemWorkflow(long id, long itemId, WorkflowTransitionInput input) {
        ServiceOrder order = serviceOrders.findById(id, scope().providerId().value())
                .map(this::requireOrderAccess)
                .orElseThrow(() -> new NotFoundException("Ordem de serviço não encontrada."));
        if (input == null || input.targetStage() == null || input.targetStage().isBlank()) {
            throw new InvalidOperationException("Informe o estágio de destino.");
        }
        WorkflowStage target;
        try {
            target = WorkflowStage.valueOf(input.targetStage().trim());
        } catch (IllegalArgumentException exception) {
            throw new InvalidOperationException("Estágio de fluxo operacional inválido.");
        }
        TenantScopePort.TenantScope currentScope = scope();
        if (currentScope.username() == null || currentScope.username().isBlank()) {
            throw new BusinessConflictException("Não foi possível identificar o usuário autenticado para a auditoria.");
        }
        ServiceOrder transitioned = order.transitionItemWorkflow(itemId, target, currentScope.username(),
                input.responsibleName(), input.note(), Instant.now());
        return serviceOrderView(serviceOrders.save(transitioned, scope().providerId().value()));
    }

    @Override
    public List<EquipmentView> equipment(Long customerId, EquipmentFamily family, EquipmentStatus status) {
        requireEquipmentPorts();
        Long scopedCustomerId = customerFilter(customerId);
        if (!scope().admin() && scopedCustomerId == null) return List.of();
        return equipmentStore.findAll(scope().providerId().value(), scopedCustomerId, family, status).stream().map(item -> equipmentView(item, true)).toList();
    }

    @Override
    public EquipmentPage equipmentPage(Long customerId, EquipmentFamily family, EquipmentStatus status,
                                       String search, int page, int size) {
        requireEquipmentPorts();
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw new InvalidOperationException("Informe página a partir de zero e tamanho entre 1 e 100.");
        }
        String term = search == null ? "" : search.trim();
        if (term.length() > 180) throw new InvalidOperationException("A busca aceita até 180 caracteres.");
        Long scopedCustomerId = customerFilter(customerId);
        if (scopedCustomerId == null && !scope().admin()) return new EquipmentPage(List.of(), 0, page, size);
        EquipmentStore.Matches matches = equipmentStore.findPage(scope().providerId().value(), scopedCustomerId, family, status, term, page, size);
        return new EquipmentPage(matches.items().stream().map(this::equipmentView).toList(), matches.total(), page, size);
    }

    @Override
    public EquipmentView equipment(long id) {
        requireEquipmentPorts();
        return equipmentStore.findById(new EquipmentId(id), scope().providerId().value()).map(this::requireEquipmentAccess).map(item -> equipmentView(item, true))
                .orElseThrow(() -> new NotFoundException("Equipamento não encontrado."));
    }

    @Override
    public EquipmentView createEquipment(EquipmentInput input) {
        requireEquipmentPorts();
        if (input.family() == null) throw new InvalidOperationException("Informe a família do equipamento.");
        EquipmentFamilyExtensionPort extension = requireFamilyExtension(input.family());
        Customer customer = requireActiveCustomer(input.customerId());
        Equipment created = equipmentStore.save(new Equipment(null, customer, input.family(), input.locationDescription(),
                EquipmentStatus.ACTIVE, input.displayLabel()), scope().providerId().value());
        extension.saveDetails(created.id(), normalizedDetails(input.details()));
        return equipmentView(created, true);
    }

    @Override
    public EquipmentView updateEquipment(long id, EquipmentInput input) {
        requireEquipmentPorts();
        Equipment current = equipmentStore.findById(new EquipmentId(id), scope().providerId().value())
                .map(this::requireEquipmentAccess)
                .orElseThrow(() -> new NotFoundException("Equipamento não encontrado."));
        if (input.family() != current.family()) {
            throw new InvalidOperationException("A família do equipamento não pode ser alterada após o cadastro.");
        }
        EquipmentFamilyExtensionPort extension = requireFamilyExtension(current.family());
        Customer customer = requireCustomer(input.customerId());
        if (!customer.active() && !customer.id().equals(current.customer().id())) {
            throw new InvalidOperationException("Não é possível vincular o equipamento a um cliente inativo.");
        }
        Equipment updated = equipmentStore.save(new Equipment(current.id(), customer, current.family(),
                input.locationDescription(), current.status(), input.displayLabel()), scope().providerId().value());
        extension.saveDetails(updated.id(), normalizedDetails(input.details()));
        return equipmentView(updated, true);
    }

    @Override
    public List<EquipmentGroupView> equipmentGroups(long customerId) {
        requireEquipmentPorts();
        Customer customer = requireCustomer(customerId);
        return equipmentGroupStore.findByCustomerId(customer.id(), scope().providerId().value()).stream().map(this::equipmentGroupView).toList();
    }

    @Override
    public EquipmentGroupView createEquipmentGroup(EquipmentGroupInput input) {
        requireEquipmentPorts();
        Customer customer = requireCustomer(input.customerId());
        if (input.equipmentIds() != null && !input.equipmentIds().isEmpty()) {
            validateGroupMembers(customer.id(), null, input.kind(), input.equipmentIds());
        }
        EquipmentGroup group = new EquipmentGroup(null, customer, input.name(), input.kind(), toEquipmentIds(input.equipmentIds()));
        return equipmentGroupView(equipmentGroupStore.save(group, scope().providerId().value()));
    }

    @Override
    public EquipmentGroupView replaceEquipmentGroupMembers(long groupId, List<Long> equipmentIds) {
        requireEquipmentPorts();
        EquipmentGroup current = equipmentGroupStore.findById(groupId, scope().providerId().value())
                .map(this::requireGroupAccess)
                .orElseThrow(() -> new NotFoundException("Grupo de equipamentos não encontrado."));
        List<Long> members = equipmentIds == null ? List.of() : equipmentIds;
        validateGroupMembers(current.customer().id(), current.id(), current.kind(), members);
        return equipmentGroupView(equipmentGroupStore.save(current.withMembers(toEquipmentIds(members)), scope().providerId().value()));
    }

    @Override
    public List<ServiceOrderView> history(long extinguisherId) {
        requireExtinguisher(extinguisherId);
        var current = scope();
        return serviceOrders.findCompletedByExtinguisherId(extinguisherId, current.providerId().value()).stream()
                .filter(order -> canAccessOrder(current, order)).map(this::serviceOrderView).toList();
    }

    @Override
    public List<SaleView> sales() {
        var current = scope();
        List<Sale> visible = current.admin() ? sales.findAll(current.providerId().value())
                : current.customerId() == null ? List.of() : sales.findByCustomerId(current.customerId(), current.providerId().value());
        return visible.stream().map(this::saleView).toList();
    }

    @Override
    public SaleView createSale(SaleInput input) {
        return saleView(sales.save(new Sale(null, requireActiveCustomer(input.customerId()), input.equipmentType().trim(),
                input.quantity(), input.unitPrice(), input.saleDate(), clean(input.notes())), scope().providerId().value()));
    }

    @Override
    public DashboardView dashboard() {
        TenantScopePort.TenantScope currentScope = scope();
        Long customerId = currentScope.customerId();
        LocalDate today = LocalDate.now();
        LocalDate dueSoonLimit = today.plusDays(DUE_SOON_DAYS);
        List<Extinguisher> tenantExtinguishers = currentScope.admin() ? extinguishers.findAll(currentScope.providerId().value())
                : customerId == null ? List.of() : extinguishers.findByCustomerId(customerId, currentScope.providerId().value());
        List<Extinguisher> active = tenantExtinguishers.stream()
                .filter(item -> item.status() != ExtinguisherStatus.RETIRED).toList();
        List<DueItemView> dueItems = new ArrayList<>();
        long overdue = 0;
        long dueSoon = 0;
        for (Extinguisher item : active) {
            LocalDate inspection = item.nextInspectionDate();
            LocalDate recharge = item.nextRechargeDate();
            boolean isOverdue = before(inspection, today) || before(recharge, today);
            boolean isDueSoon = inRange(inspection, today, dueSoonLimit) || inRange(recharge, today, dueSoonLimit);
            if (isOverdue) overdue++;
            else if (isDueSoon) dueSoon++;
            addDueItem(dueItems, item, inspection, today, dueSoonLimit, "INSPECTION");
            addDueItem(dueItems, item, recharge, today, dueSoonLimit, "RECHARGE");
        }
        dueItems.sort(Comparator.comparing(DueItemView::dueDate));
        List<RecentOrderView> recentOrders = serviceOrders.findRecentVisible(currentScope, 8);
        long activeCustomerCount = currentScope.admin() ? customers.countActive(currentScope.providerId().value())
                : customerId == null ? 0 : (requireCustomer(customerId).active() ? 1 : 0);
        long extinguisherCount = tenantExtinguishers.size();
        long openOrders = serviceOrders.countVisibleByStatus(currentScope, ServiceOrderStatus.OPEN);
        return new DashboardView(activeCustomerCount, extinguisherCount, openOrders, overdue, dueSoon,
                dueItems.stream().limit(12).toList(), recentOrders);
    }

    private Customer requireCustomer(long id) {
        Customer customer = customers.findById(id, scope().providerId().value()).orElseThrow(() -> new NotFoundException("Cliente não encontrado."));
        ensureCustomerAccess(customer, "Cliente não encontrado.");
        return customer;
    }

    private Customer requireActiveCustomer(long id) {
        Customer customer = requireCustomer(id);
        if (!customer.active()) {
            throw new BusinessConflictException("Não é possível iniciar uma nova operação para um cliente inativo.");
        }
        return customer;
    }

    private Extinguisher requireExtinguisher(long id) {
        Extinguisher extinguisher = extinguishers.findById(id, scope().providerId().value())
                .orElseThrow(() -> new NotFoundException("Extintor não encontrado."));
        ensureCustomerAccess(extinguisher.customer(), "Extintor não encontrado.");
        return extinguisher;
    }

    private TenantScopePort.TenantScope scope() { return tenantScope.currentScope(); }

    private Long customerFilter(Long requestedCustomerId) {
        TenantScopePort.TenantScope current = scope();
        if (current.admin()) return requestedCustomerId;
        if (current.customerId() == null) {
            if (requestedCustomerId != null) throw new NotFoundException("Cliente não encontrado.");
            return null;
        }
        if (requestedCustomerId != null && !requestedCustomerId.equals(current.customerId())) {
            throw new NotFoundException("Cliente não encontrado.");
        }
        return current.customerId();
    }

    private void ensureCustomerAccess(Customer customer, String message) {
        TenantScopePort.TenantScope current = scope();
        if (!current.admin() && (current.customerId() == null || !current.customerId().equals(customer.id()))) {
            throw new NotFoundException(message);
        }
    }

    private Equipment requireEquipmentAccess(Equipment equipment) {
        ensureCustomerAccess(equipment.customer(), "Equipamento não encontrado.");
        return equipment;
    }

    private EquipmentGroup requireGroupAccess(EquipmentGroup group) {
        ensureCustomerAccess(group.customer(), "Grupo de equipamentos não encontrado.");
        return group;
    }

    private ServiceOrder requireOrderAccess(ServiceOrder order) {
        if (!canAccessOrder(scope(), order)) throw new NotFoundException("Ordem de serviço não encontrada.");
        return order;
    }

    // Ownership may have changed since the order was recorded.
    private boolean canAccessOrder(TenantScopePort.TenantScope current, ServiceOrder order) {
        Long id = current.customerId();
        return current.admin() || (id != null && id.equals(order.customer().id())
                && (order.extinguisher() == null || id.equals(order.extinguisher().customer().id()))
                && order.items().stream().allMatch(item -> id.equals(item.equipment().customer().id())));
    }

    private List<ServiceOrder> visibleOrders() {
        TenantScopePort.TenantScope current = scope();
        return current.admin() ? serviceOrders.findAll(current.providerId().value())
                : current.customerId() == null ? List.of() : serviceOrders.findByCustomerId(current.customerId(), current.providerId().value())
                        .stream().filter(order -> canAccessOrder(current, order)).toList();
    }

    private Extinguisher recordExtinguisherItem(ServiceOrderItem item,
                                                LocalDate nextInspectionDate, LocalDate nextRechargeDate) {
        if (item.equipment().family() != EquipmentFamily.EXTINGUISHER) return null;
        Extinguisher current = requireExtinguisher(item.equipment().id().value());
        return extinguishers.save(current.recordService(serviceTypeForExtinguisher(item.activityType()),
                item.outcome(), item.completedAt(), nextInspectionDate, nextRechargeDate), scope().providerId().value());
    }

    private ServiceType serviceTypeForExtinguisher(String activityType) {
        try {
            return ServiceType.valueOf(activityType);
        } catch (RuntimeException exception) {
            throw new InvalidOperationException("Atividade não reconhecida para extintor.");
        }
    }

    private ServiceItemOutcome itemOutcome(String outcome) {
        if (outcome == null || outcome.isBlank()) return null;
        try {
            return ServiceItemOutcome.valueOf(outcome);
        } catch (RuntimeException exception) {
            throw new InvalidOperationException("Resultado de item inválido.");
        }
    }

    private void validateGroupMembers(long customerId, Long currentGroupId, String kind, List<Long> ids) {
        if (kind == null || kind.isBlank()) throw new InvalidOperationException("Informe o tipo do grupo.");
        if (ids == null) return;
        if (new HashSet<>(ids).size() != ids.size()) {
            throw new InvalidOperationException("Um equipamento não pode aparecer mais de uma vez no mesmo grupo.");
        }
        List<Equipment> members = equipmentStore.findByIds(toEquipmentIds(ids), scope().providerId().value());
        if (members.size() != ids.size()) throw new NotFoundException("Um ou mais equipamentos não foram encontrados.");
        if (members.stream().anyMatch(item -> !item.customer().id().equals(customerId))) {
            if (!scope().admin()) throw new NotFoundException("Um ou mais equipamentos não foram encontrados.");
            throw new InvalidOperationException("Todos os equipamentos do grupo devem pertencer ao mesmo cliente.");
        }
        Set<Long> requested = Set.copyOf(ids);
        boolean alreadyGrouped = equipmentGroupStore.findByCustomerId(customerId, scope().providerId().value()).stream()
                .filter(group -> !Objects.equals(group.id(), currentGroupId))
                .filter(group -> group.kind().equalsIgnoreCase(kind.trim()))
                .flatMap(group -> group.equipmentIds().stream())
                .anyMatch(itemId -> requested.contains(itemId.value()));
        if (alreadyGrouped) {
            throw new BusinessConflictException("Um equipamento já pertence a outro grupo deste tipo para o cliente.");
        }
    }

    private List<EquipmentId> toEquipmentIds(List<Long> ids) {
        return ids == null ? List.of() : ids.stream().map(EquipmentId::new).toList();
    }

    private void requireEquipmentPorts() {
        if (equipmentStore == null || equipmentGroupStore == null) {
            throw new IllegalStateException("As portas de equipamento não foram configuradas.");
        }
    }

    private CustomerView customerView(Customer customer) {
        return new CustomerView(customer.id(), customer.companyName(), customer.document(), customer.contactName(),
                customer.phone(), customer.email(), customer.address(), customer.active());
    }

    private ExtinguisherView extinguisherView(Extinguisher item) {
        return new ExtinguisherView(item.id(), item.serialNumber(), item.equipmentType(), item.capacityKg(),
                item.manufacturer(), item.customer().id(), item.customer().companyName(), item.location(), item.status().name(),
                item.lastInspectionDate(), item.nextInspectionDate(), item.nextRechargeDate());
    }

    private EquipmentView equipmentView(Equipment item) { return equipmentView(item, false); }

    private EquipmentView equipmentView(Equipment item, boolean includeDetails) {
        return new EquipmentView(item.id().value(), item.customer().id(), item.customer().companyName(),
                item.family().name(), item.locationDescription(), item.status().name(), item.displayLabel(),
                includeDetails ? familyExtensions.containsKey(item.family())
                        ? familyExtensions.get(item.family()).findDetails(item.id()).orElse(Map.of()) : Map.of()
                        : null);
    }

    private EquipmentFamilyExtensionPort requireFamilyExtension(EquipmentFamily family) {
        EquipmentFamilyExtensionPort extension = familyExtensions.get(family);
        if (extension == null) throw new InvalidOperationException("A extensão técnica desta família ainda não está disponível.");
        return extension;
    }

    private Map<String, Object> normalizedDetails(Map<String, Object> details) {
        return details == null ? Map.of() : Collections.unmodifiableMap(new java.util.LinkedHashMap<>(details));
    }

    private EquipmentGroupView equipmentGroupView(EquipmentGroup group) {
        List<EquipmentId> members = group.equipmentIds();
        if (!members.isEmpty() && !scope().admin()) {
            Set<EquipmentId> owned = equipmentStore.findByIds(members, scope().providerId().value()).stream()
                    .filter(item -> group.customer().id().equals(item.customer().id()))
                    .map(Equipment::id).collect(Collectors.toSet());
            members = members.stream().filter(owned::contains).toList();
        }
        return new EquipmentGroupView(group.id(), group.customer().id(), group.name(), group.kind(),
                members.stream().map(EquipmentId::value).toList());
    }

    private ServiceOrderView serviceOrderView(ServiceOrder order) {
        List<ServiceOrderItemView> items = order.items().stream().map(item -> new ServiceOrderItemView(item.id(),
                item.equipment().id().value(), item.equipment().family().name(), item.equipment().displayLabel(),
                item.activityType(), item.status().name(), item.result(),
                item.outcome() == null ? null : item.outcome().name(), item.completedAt(), item.nextDate(),
                item.executionMode() == null ? null : item.executionMode().name(),
                item.workflowStage() == null ? null : item.workflowStage().name(),
                item.workflowHistory().stream().map(event -> new WorkflowTransitionView(event.id(),
                        event.fromStage() == null ? null : event.fromStage().name(), event.toStage().name(),
                        event.actor(), event.occurredAt(), event.responsibleName(), event.note())).toList())).toList();
        return new ServiceOrderView(order.id(), order.customer().id(), order.customer().companyName(),
                order.extinguisher() == null ? null : order.extinguisher().id(),
                order.extinguisher() == null ? null : order.extinguisher().serialNumber(),
                order.type() == null ? (items.size() == 1 ? items.get(0).activityType() : null) : order.type().name(),
                order.status().name(), order.scheduledDate(), order.technician(), order.notes(), order.result(),
                order.createdAt(), order.completedAt(), items);
    }

    private SaleView saleView(Sale sale) {
        return new SaleView(sale.id(), sale.customer().id(), sale.customer().companyName(), sale.equipmentType(),
                sale.quantity(), sale.unitPrice(), sale.saleDate(), sale.notes());
    }

    private void addDueItem(List<DueItemView> result, Extinguisher extinguisher, LocalDate date, LocalDate today,
                            LocalDate limit, String dueType) {
        if (date != null && !date.isBefore(today) && !date.isAfter(limit)) {
            result.add(new DueItemView(extinguisher.id(), extinguisher.serialNumber(),
                    extinguisher.customer().companyName(), date, dueType));
        }
    }

    private boolean before(LocalDate date, LocalDate boundary) { return date != null && date.isBefore(boundary); }
    private boolean inRange(LocalDate date, LocalDate start, LocalDate end) {
        return date != null && !date.isBefore(start) && !date.isAfter(end);
    }
    private String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
