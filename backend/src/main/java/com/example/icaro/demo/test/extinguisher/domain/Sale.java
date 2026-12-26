package com.example.icaro.demo.test.extinguisher.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Sale(Long id, Customer customer, String equipmentType, Integer quantity,
                   BigDecimal unitPrice, LocalDate saleDate, String notes) {}
