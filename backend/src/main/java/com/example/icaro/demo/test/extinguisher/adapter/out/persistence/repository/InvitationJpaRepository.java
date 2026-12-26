package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.InvitationJpaEntity;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InvitationJpaRepository extends JpaRepository<InvitationJpaEntity, Long> {
    @Query("select (count(i) > 0) from InvitationJpaEntity i where lower(i.username) = lower(:username) and i.consumedAt is null and i.expiresAt > :now")
    boolean existsActiveForUsername(@Param("username") String username, @Param("now") Instant now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from InvitationJpaEntity i where i.codeHash = :codeHash")
    Optional<InvitationJpaEntity> findByCodeHashForUpdate(@Param("codeHash") String codeHash);
}
