package com.previx.platform.extinguisher.evidence.adapter.out.persistence;

import com.previx.platform.extinguisher.adapter.out.persistence.entity.ServiceOrderItemJpaEntity;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.ServiceOrderItemJpaRepository;
import com.previx.platform.extinguisher.evidence.application.port.out.ServiceOrderItemOwnershipPort;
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
    public Optional<Long> findCustomerId(Long orderId, Long itemId, long providerId) {
        return items.findByIdAndServiceOrder_IdAndServiceOrder_Customer_Provider_Id(itemId, orderId, providerId)
                .filter(item -> item.getServiceOrder().getId().equals(orderId))
                .map(ServiceOrderItemJpaEntity::getServiceOrder)
                .map(order -> order.getCustomer().getId());
    }
}
