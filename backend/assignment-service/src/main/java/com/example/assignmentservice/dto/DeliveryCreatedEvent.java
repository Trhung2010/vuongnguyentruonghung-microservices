package com.example.assignmentservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DeliveryCreatedEvent(
        String eventId,
        Long deliveryId,
        String trackingCode,
        Long customerId,
        String customerName,
        String pickupAddress,
        String deliveryAddress,
        BigDecimal shippingFee,
        BigDecimal codAmount,
        BigDecimal totalAmount,
        LocalDateTime createdAt
) {}
