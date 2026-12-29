package com.previx.platform.extinguisher.adapter.out.persistence.repository;

import com.previx.platform.extinguisher.adapter.out.persistence.entity.UserAccountJpaEntity;
import java.util.Optional;
import java.util.List;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountJpaRepository extends JpaRepository<UserAccountJpaEntity, Long> {
    @org.springframework.data.jpa.repository.Query("select u.provider.id as providerId, c.id as customerId from UserAccountJpaEntity u left join u.customer c where u.usernameNormalized = :username")
    Optional<TenantScopeProjection> findTenantScopeByUsernameNormalized(@org.springframework.data.repository.query.Param("username") String username);

    interface TenantScopeProjection {
        Long getProviderId();
        Long getCustomerId();
    }

    Optional<UserAccountJpaEntity> findByUsernameNormalized(String normalizedUsername);
    @org.springframework.data.jpa.repository.Query("select u from UserAccountJpaEntity u join fetch u.provider left join fetch u.customer where u.usernameNormalized = :username")
    Optional<UserAccountJpaEntity> findByUsernameNormalizedWithCustomer(@org.springframework.data.repository.query.Param("username") String username);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select u from UserAccountJpaEntity u where u.usernameNormalized = :username")
    Optional<UserAccountJpaEntity> findByUsernameNormalizedForUpdate(@org.springframework.data.repository.query.Param("username") String username);
    boolean existsByUsernameNormalized(String normalizedUsername);
    boolean existsByCustomer_Id(long customerId);
    List<UserAccountJpaEntity> findAllByProvider_IdAndCustomer_IdIsNotNullOrderByUsernameNormalizedAsc(long providerId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select u from UserAccountJpaEntity u where u.customer.id = :customerId and u.provider.id = :providerId")
    Optional<UserAccountJpaEntity> findByCustomerIdAndProviderIdForUpdate(@org.springframework.data.repository.query.Param("customerId") long customerId,
                                                                          @org.springframework.data.repository.query.Param("providerId") long providerId);
    Optional<UserAccountJpaEntity> findByIdAndFirstAccessPendingTrue(long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select u from UserAccountJpaEntity u where u.id = :id")
    Optional<UserAccountJpaEntity> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") long id);
    @org.springframework.data.jpa.repository.Query("select u from UserAccountJpaEntity u join fetch u.provider left join fetch u.customer where u.id = :id")
    Optional<UserAccountJpaEntity> findByIdWithCustomer(@org.springframework.data.repository.query.Param("id") long id);
}
