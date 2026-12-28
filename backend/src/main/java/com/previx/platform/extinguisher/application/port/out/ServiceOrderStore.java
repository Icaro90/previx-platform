package com.previx.platform.extinguisher.application.port.out;

import com.previx.platform.extinguisher.domain.ServiceOrder;
import com.previx.platform.extinguisher.domain.ServiceOrderStatus;
import com.previx.platform.extinguisher.application.dto.MvpData.RecentOrderView;
import com.previx.platform.extinguisher.application.port.out.TenantScopePort.TenantScope;
import java.util.List;
import java.util.Optional;

public interface ServiceOrderStore {
    List<ServiceOrder> findAll();
    default List<ServiceOrder> findByCustomerId(long customerId) {
        return findAll().stream().filter(order -> order.customer().id().equals(customerId)).toList();
    }
    List<ServiceOrder> findCompletedByExtinguisherId(long extinguisherId);
    Optional<ServiceOrder> findById(long id);
    ServiceOrder save(ServiceOrder serviceOrder);
    long countByStatus(ServiceOrderStatus status);
    List<RecentOrderView> findRecentVisible(TenantScope scope, int limit);
    long countVisibleByStatus(TenantScope scope, ServiceOrderStatus status);
}
