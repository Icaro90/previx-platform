package com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository;

import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.AccountAccessTokenJpaEntity;
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.entity.AccountAccessTokenJpaEntity.TokenPurpose;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AccountAccessTokenJpaRepository extends JpaRepository<AccountAccessTokenJpaEntity, Long> {
    Optional<AccountAccessTokenJpaEntity> findByTokenHash(String tokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from AccountAccessTokenJpaEntity t join fetch t.user where t.tokenHash = :tokenHash")
    Optional<AccountAccessTokenJpaEntity> findByTokenHashForUpdate(@Param("tokenHash") String tokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from AccountAccessTokenJpaEntity t where t.user.id = :userId and t.purpose = :purpose and t.consumedAt is null")
    List<AccountAccessTokenJpaEntity> findUnusedForUserAndPurposeForUpdate(@Param("userId") long userId,
                                                                           @Param("purpose") TokenPurpose purpose);
}
