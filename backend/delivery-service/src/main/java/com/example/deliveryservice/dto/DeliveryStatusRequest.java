package com.example.deliveryservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record DeliveryStatusRequest(
        @NotBlank(message = "Trạng thái không được để trống")
        @Pattern(
                regexp = "^(PENDING|CONFIRMED|IN_TRANSIT|DELIVERED|CANCELLED)$",
                message = "Trạng thái hợp lệ: PENDING, CONFIRMED, IN_TRANSIT, DELIVERED, CANCELLED"
        )
        String status
) {}
