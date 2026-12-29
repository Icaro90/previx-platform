package com.previx.platform.extinguisher.evidence.application.port.out;

import java.util.Optional;

public interface ServiceOrderItemOwnershipPort {
    Optional<Long> findCustomerId(Long orderId, Long itemId, long providerId);
}
