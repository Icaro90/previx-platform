package com.example.icaro.demo.test.extinguisher.application;

import com.example.icaro.demo.test.extinguisher.application.port.in.DirectServiceUseCase;
import com.example.icaro.demo.test.extinguisher.application.port.in.MvpUseCases;
import com.example.icaro.demo.test.extinguisher.application.port.out.DirectServiceStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.TenantScopePort;
import com.example.icaro.demo.test.extinguisher.domain.BusinessConflictException;
import com.example.icaro.demo.test.extinguisher.domain.InvalidOperationException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

public class DirectServiceApplicationService implements DirectServiceUseCase {
    private final MvpUseCases orders;
    private final TenantScopePort scope;
    private final DirectServiceStore registrations;

    public DirectServiceApplicationService(MvpUseCases orders, TenantScopePort scope, DirectServiceStore registrations) {
        this.orders = orders;
        this.scope = scope;
        this.registrations = registrations;
    }

    @Override
    public Receipt register(Command command) {
        var key = authorizedKey(command);
        return replay(key, command).orElseGet(() -> {
            var item = new MvpUseCases.ServiceOrderItemInput(command.equipmentId(), command.activityType());
            var order = orders.createServiceOrder(new MvpUseCases.ServiceOrderInput(
                    key.customerId(), null, null, List.of(item), null, null, null));
            long itemId = order.items().getFirst().id();
            orders.completeServiceOrderItem(order.id(), itemId, new MvpUseCases.CompleteServiceOrderInput(
                    command.result(), command.completedAt(), null, null, command.outcome(), command.nextDate()));
            registrations.save(key, itemId);
            return new Receipt(order.id(), itemId);
        });
    }

    public Optional<Receipt> replay(Command command) {
        return replay(authorizedKey(command), command);
    }

    private Optional<Receipt> replay(DirectServiceStore.Key key, Command command) {
        return registrations.find(key).map(previous -> {
            if (!previous.command().equals(command)) {
                throw new BusinessConflictException("Este envio já foi registrado com outros dados. Confira a ordem antes de registrar novamente.");
            }
            return previous.receipt();
        });
    }

    private DirectServiceStore.Key authorizedKey(Command command) {
        var equipment = orders.equipment(command.equipmentId());
        var activities = switch (equipment.family()) {
            case "HYDRANT" -> Set.of("INSPECTION", "ACCEPTANCE", "MAINTENANCE", "TEST");
            case "FIRE_HOSE" -> Set.of("INSPECTION", "HYDROSTATIC_TEST", "MAINTENANCE");
            case "VALVE" -> Set.of("INSPECTION", "ACTUATION_TEST", "TIGHTNESS_TEST", "PRESSURE_TEST", "MAINTENANCE");
            default -> throw new InvalidOperationException("Equipamento incompatível com atendimento direto.");
        };
        if (!activities.contains(command.activityType())) {
            throw new InvalidOperationException("Atividade incompatível com o equipamento.");
        }
        String actor = scope.currentScope().username().trim().toLowerCase(Locale.ROOT);
        return new DirectServiceStore.Key(equipment.customerId(), actor, command.requestId());
    }
}
