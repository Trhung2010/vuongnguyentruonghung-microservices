package com.example.deliveryservice.dto;

import java.math.BigDecimal;

public record ServiceTypeResponse(
        Long id,
        String code,
        String name,
        String description,
        BigDecimal baseFee,
        BigDecimal feePerKg,
        Integer estimatedHours,
        Boolean active
) {}
