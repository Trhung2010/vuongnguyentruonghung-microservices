package com.example.deliveryservice.dto;

public record CustomerAddressResponse(
        Long id,
        Long customerId,
        String label,
        String recipientName,
        String recipientPhone,
        String fullAddress,
        Boolean isDefault
) {}
