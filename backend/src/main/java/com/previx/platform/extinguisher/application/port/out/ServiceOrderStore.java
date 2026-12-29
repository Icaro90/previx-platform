package com.previx.platform.extinguisher.application.port.out;

import com.previx.platform.extinguisher.domain.ServiceOrder;
import com.previx.platform.extinguisher.domain.ServiceOrderStatus;
import com.previx.platform.extinguisher.application.dto.MvpData.RecentOrderView;
import com.previx.platform.extinguisher.application.port.out.TenantScopePort.TenantScope;
import java.util.List;
import java.util.Optional;

public interface ServiceOrderStore {
    List<ServiceOrder> findAll(long providerId);
    List<ServiceOrder> findByCustomerId(long customerId, long providerId);
    List<ServiceOrder> findCompletedByExtinguisherId(long extinguisherId, long providerId);
    Optional<ServiceOrder> findById(long id, long providerId);
    ServiceOrder save(ServiceOrder serviceOrder, long providerId);
    List<RecentOrderView> findRecentVisible(TenantScope scope, int limit);
    long countVisibleByStatus(TenantScope scope, ServiceOrderStatus status);
}
