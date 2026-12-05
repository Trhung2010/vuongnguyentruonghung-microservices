package com.example.shared.messaging;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Contract shared by Delivery Service (producer) and Customer Service (consumer).
 * Keep the fully-qualified class name and fields identical in both services.
 */
public record DeliveryCreatedEvent(
        String eventId,
        Long customerId,
        Long deliveryId,
        String trackingCode,
        String receiverName,
        String deliveryAddress,
        BigDecimal totalAmount,
        LocalDateTime occurredAt
) {}
