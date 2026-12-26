package com.example.deliveryservice.dto;

import java.time.LocalDateTime;

public record DeliveryReminderEvent(
        String eventId,
        Long deliveryId,
        String trackingCode,
        String status,
        String message,
        LocalDateTime triggeredAt
) {}
