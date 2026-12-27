package com.example.icaro.demo.test.extinguisher.evidence.adapter.persistence;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.ServiceOrderItemJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.ServiceOrderItemJpaRepository;
import com.example.icaro.demo.test.extinguisher.evidence.application.port.ServiceOrderItemOwnershipPort;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class EvidenceItemOwnershipJpaAdapter implements ServiceOrderItemOwnershipPort {
    private final ServiceOrderItemJpaRepository items;

    public EvidenceItemOwnershipJpaAdapter(ServiceOrderItemJpaRepository items) {
        this.items = items;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Long> findCustomerId(Long orderId, Long itemId) {
        return items.findById(itemId)
                .filter(item -> item.getServiceOrder().getId().equals(orderId))
                .map(ServiceOrderItemJpaEntity::getServiceOrder)
                .map(order -> order.getCustomer().getId());
    }
}
