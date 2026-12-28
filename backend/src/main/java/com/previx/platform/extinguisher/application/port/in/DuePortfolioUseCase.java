package com.previx.platform.extinguisher.application.port.in;

import com.previx.platform.extinguisher.application.dto.DuePortfolioData.DuePortfolioPage;
import com.previx.platform.extinguisher.application.dto.DuePortfolioData.DuePortfolioSummary;
import com.previx.platform.extinguisher.domain.EquipmentFamily;

public interface DuePortfolioUseCase {
    DuePortfolioPage list(Long customerId, EquipmentFamily family, String status, int page, int size);
    DuePortfolioSummary summary(Long customerId);
}
