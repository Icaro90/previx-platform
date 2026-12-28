package com.previx.platform.extinguisher.application.port.out;

import com.previx.platform.extinguisher.domain.Extinguisher;
import java.util.List;
import java.util.Optional;

public interface ExtinguisherStore {
    List<Extinguisher> findAll();
    List<Extinguisher> findByCustomerId(long customerId);
    Optional<Extinguisher> findById(long id);
    Extinguisher save(Extinguisher extinguisher);
    long count();
    default long countByCustomerId(long customerId) { return findByCustomerId(customerId).size(); }
}
