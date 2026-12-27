package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.CustomerJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerJpaRepository extends JpaRepository<CustomerJpaEntity, Long> {
    long countByActiveTrue();
}
