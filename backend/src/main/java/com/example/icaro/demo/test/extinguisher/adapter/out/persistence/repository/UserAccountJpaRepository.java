package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.UserAccountJpaEntity;
import java.util.Optional;
import java.util.List;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountJpaRepository extends JpaRepository<UserAccountJpaEntity, Long> {
    Optional<UserAccountJpaEntity> findByUsernameNormalized(String normalizedUsername);
    boolean existsByUsernameNormalized(String normalizedUsername);
    boolean existsByCustomer_Id(long customerId);
    List<UserAccountJpaEntity> findAllByFirstAccessPendingTrueOrderByUsernameNormalizedAsc();
    Optional<UserAccountJpaEntity> findByIdAndFirstAccessPendingTrue(long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select u from UserAccountJpaEntity u where u.id = :id")
    Optional<UserAccountJpaEntity> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") long id);
}
