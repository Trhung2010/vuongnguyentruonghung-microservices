package com.example.assignmentservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AssignmentRequest(
        @NotNull(message = "Mã đơn giao hàng không được để trống")
        @Positive(message = "Mã đơn giao hàng phải lớn hơn 0")
        Long deliveryId,

        @NotNull(message = "Mã tài xế không được để trống")
        @Positive(message = "Mã tài xế phải lớn hơn 0")
        Long driverId,

        @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
        String note
) {}
