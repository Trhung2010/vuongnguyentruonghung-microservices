package com.example.assignmentservice.dto;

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
        BigDecimal shippingFee,
        BigDecimal codAmount,
        BigDecimal totalAmount,
        String status,
        LocalDateTime createdAt
) {}
