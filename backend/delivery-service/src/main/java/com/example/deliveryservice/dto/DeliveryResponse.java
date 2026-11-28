package com.example.deliveryservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DeliveryResponse(
        Long id,
        String trackingCode,
        Long customerId,
        String customerName,
        String customerPhone,
        String pickupAddress,
        String receiverName,
        String receiverPhone,
        String deliveryAddress,
        String packageDescription,
        BigDecimal weightKg,
        BigDecimal codAmount,
        BigDecimal shippingFee,
        BigDecimal totalAmount,
        String status,
        String note,
        LocalDateTime createdAt,
        Long serviceTypeId,
        String serviceTypeCode,
        String serviceTypeName,
        Integer estimatedHours
) {}
