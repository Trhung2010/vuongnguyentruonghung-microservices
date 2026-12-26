package com.example.paymentservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        String paymentCode,
        Long deliveryId,
        String trackingCode,
        Long customerId,
        String customerName,
        BigDecimal shippingFee,
        BigDecimal codAmount,
        BigDecimal totalAmount,
        String paymentMethod,
        String status,
        String note,
        LocalDateTime paidAt,
        LocalDateTime createdAt
) {}
