package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.PasswordResetRequestJpaEntity;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PasswordResetRequestJpaRepository extends JpaRepository<PasswordResetRequestJpaEntity, Long> {
    boolean existsByUser_IdAndProcessedAtIsNull(long userId);

    @Query("select r from PasswordResetRequestJpaEntity r join fetch r.user u left join fetch u.customer where r.processedAt is null order by r.requestedAt asc")
    List<PasswordResetRequestJpaEntity> findPendingWithUser();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from PasswordResetRequestJpaEntity r join fetch r.user u left join fetch u.customer where r.id = :id")
    Optional<PasswordResetRequestJpaEntity> findByIdForUpdate(@Param("id") long id);
}
