package com.example.icaro.demo.test.extinguisher.adapter.out.persistence;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.ServiceOrderItemJpaEntity;
import com.example.icaro.demo.test.extinguisher.application.port.in.DirectServiceUseCase.Command;
import com.example.icaro.demo.test.extinguisher.application.port.in.DirectServiceUseCase.Receipt;
import com.example.icaro.demo.test.extinguisher.application.port.out.DirectServiceStore;
import jakarta.persistence.EntityManager;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class DirectServiceJpaAdapter implements DirectServiceStore {
    private final EntityManager persistence;

    public DirectServiceJpaAdapter(EntityManager persistence) {
        this.persistence = persistence;
    }

    @Override
    public Optional<Registration> find(Key key) {
        // Completed items already contain the immutable submission, including the technician's notes.
        var query = persistence.createNativeQuery("""
                SELECT i.* FROM direct_service_requests r
                JOIN service_order_items i ON i.id = r.item_id
                WHERE r.customer_id = ?1 AND r.actor = ?2 AND r.request_id = ?3
                """, ServiceOrderItemJpaEntity.class)
                .setParameter(1, key.customerId()).setParameter(2, key.actor()).setParameter(3, key.requestId());
        var items = query.getResultList();
        if (items.isEmpty()) return Optional.empty();
        var item = (ServiceOrderItemJpaEntity) items.getFirst();
        var command = new Command(key.requestId(), item.getEquipment().getId(), item.getActivityType(),
                item.getCompletedAt(), item.getOutcome().name(), item.getResult(), item.getNextDate());
        return Optional.of(new Registration(command, new Receipt(item.getServiceOrder().getId(), item.getId())));
    }

    @Override
    public void save(Key key, long itemId) {
        persistence.createNativeQuery("""
                INSERT INTO direct_service_requests (item_id, customer_id, actor, request_id)
                VALUES (?1, ?2, ?3, ?4)
                """)
                .setParameter(1, itemId).setParameter(2, key.customerId()).setParameter(3, key.actor())
                .setParameter(4, key.requestId()).executeUpdate();
    }
}
