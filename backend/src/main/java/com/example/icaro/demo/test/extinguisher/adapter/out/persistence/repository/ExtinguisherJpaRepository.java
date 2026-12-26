package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.ExtinguisherJpaEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExtinguisherJpaRepository extends JpaRepository<ExtinguisherJpaEntity, Long> {
    List<ExtinguisherJpaEntity> findByCustomer_IdOrderBySerialNumberAsc(Long customerId);
    List<ExtinguisherJpaEntity> findAllByOrderBySerialNumberAsc();
    boolean existsByCustomer_Id(Long customerId);
    long countByCustomer_Id(Long customerId);
}
