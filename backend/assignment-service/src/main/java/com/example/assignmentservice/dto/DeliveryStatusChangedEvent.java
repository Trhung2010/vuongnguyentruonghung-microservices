package com.example.assignmentservice.dto;

import java.time.LocalDateTime;

public record DeliveryStatusChangedEvent(
        String eventId,
        Long deliveryId,
        String trackingCode,
        String oldStatus,
        String newStatus,
        LocalDateTime changedAt
) {}
