package com.example.customerservice.dto;

import java.time.LocalDateTime;
import java.util.List;

public record CustomerResponse(
        Long id,
        String fullName,
        String phone,
        String email,
        String status,
        LocalDateTime createdAt,
        List<CustomerAddressResponse> addresses
) {}
