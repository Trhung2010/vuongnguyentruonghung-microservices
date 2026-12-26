package com.example.driverservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record DriverStatusRequest(
        @NotBlank(message = "Trạng thái không được để trống")
        @Pattern(regexp = "^(AVAILABLE|BUSY|INACTIVE)$", message = "Trạng thái chỉ nhận AVAILABLE, BUSY hoặc INACTIVE")
        String status
) {}
