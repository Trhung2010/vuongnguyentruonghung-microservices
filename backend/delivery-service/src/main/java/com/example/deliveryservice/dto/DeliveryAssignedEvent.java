package com.example.deliveryservice.dto;

import java.time.LocalDateTime;

public record DeliveryAssignedEvent(
        String eventId,
        Long assignmentId,
        Long deliveryId,
        String trackingCode,
        Long driverId,
        String driverName,
        String driverPhone,
        String vehiclePlate,
        LocalDateTime assignedAt
) {}
