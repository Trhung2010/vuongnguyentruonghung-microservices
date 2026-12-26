package com.example.assignmentservice.dto;

public record DriverResponse(
        Long id,
        String fullName,
        String phone,
        String vehicleType,
        String vehiclePlate,
        String zone,
        String status
) {}
