package com.example.deliveryservice.dto;

import java.util.List;

public record CustomerResponse(
        Long id,
        String fullName,
        String phone,
        String email,
        String status,
        List<CustomerAddressResponse> addresses
) {}
