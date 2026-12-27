package com.example.icaro.demo.test.extinguisher.application.port.in;

import com.example.icaro.demo.test.extinguisher.application.dto.DuePortfolioData.DuePortfolioPage;
import com.example.icaro.demo.test.extinguisher.application.dto.DuePortfolioData.DuePortfolioSummary;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;

public interface DuePortfolioUseCase {
    DuePortfolioPage list(Long customerId, EquipmentFamily family, String status, int page, int size);
    DuePortfolioSummary summary(Long customerId);
}
