package com.example.customerservice.dto;

public record CustomerAddressResponse(
        Long id,
        Long customerId,
        String customerName,
        String label,
        String recipientName,
        String recipientPhone,
        String streetAddress,
        String ward,
        String district,
        String city,
        String fullAddress,
        Boolean isDefault
) {}
