package com.example.paymentservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DeliveryResponse(
        Long id,
        String trackingCode,
        Long customerId,
        String customerName,
        String customerPhone,
        BigDecimal shippingFee,
        BigDecimal codAmount,
        BigDecimal totalAmount,
        String status,
        LocalDateTime createdAt
) {}
