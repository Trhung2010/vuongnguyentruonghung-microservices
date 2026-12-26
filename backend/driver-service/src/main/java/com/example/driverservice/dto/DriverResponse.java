package com.example.driverservice.dto;

import java.time.LocalDateTime;

public record DriverResponse(
        Long id,
        String fullName,
        String phone,
        String licenseNumber,
        String vehicleType,
        String vehiclePlate,
        String zone,
        String status,
        LocalDateTime createdAt
) {}
