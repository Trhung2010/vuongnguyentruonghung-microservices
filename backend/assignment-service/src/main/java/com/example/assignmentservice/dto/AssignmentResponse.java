package com.example.assignmentservice.dto;

import java.time.LocalDateTime;

public record AssignmentResponse(
        Long id,
        Long deliveryId,
        String trackingCode,
        Long driverId,
        String driverName,
        String driverPhone,
        String vehiclePlate,
        String pickupAddress,
        String deliveryAddress,
        String status,
        String note,
        LocalDateTime assignedAt,
        LocalDateTime updatedAt
) {}
