package com.example.icaro.demo.test.extinguisher.evidence.application.port;

import java.util.Optional;

public interface ServiceOrderItemOwnershipPort {
    Optional<Long> findCustomerId(Long orderId, Long itemId);
}
