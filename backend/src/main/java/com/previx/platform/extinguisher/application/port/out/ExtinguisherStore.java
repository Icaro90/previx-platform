package com.previx.platform.extinguisher.application.port.out;

import com.previx.platform.extinguisher.domain.Extinguisher;
import java.util.List;
import java.util.Optional;

public interface ExtinguisherStore {
    List<Extinguisher> findAll(long providerId);
    List<Extinguisher> findByCustomerId(long customerId, long providerId);
    Optional<Extinguisher> findById(long id, long providerId);
    Extinguisher save(Extinguisher extinguisher, long providerId);
    long count(long providerId);
    default long countByCustomerId(long customerId, long providerId) { return findByCustomerId(customerId, providerId).size(); }
}
