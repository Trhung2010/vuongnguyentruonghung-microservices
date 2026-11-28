package com.example.deliveryservice.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ServiceTypeRequest(
        @NotBlank(message = "Mã dịch vụ không được để trống")
        @Size(max = 30, message = "Mã dịch vụ tối đa 30 ký tự")
        String code,

        @NotBlank(message = "Tên dịch vụ không được để trống")
        @Size(max = 100, message = "Tên dịch vụ tối đa 100 ký tự")
        String name,

        @Size(max = 255, message = "Mô tả tối đa 255 ký tự")
        String description,

        @NotNull(message = "Phí cơ bản không được để trống")
        @PositiveOrZero(message = "Phí cơ bản phải >= 0")
        BigDecimal baseFee,

        @NotNull(message = "Phí theo kg không được để trống")
        @PositiveOrZero(message = "Phí theo kg phải >= 0")
        BigDecimal feePerKg,

        @NotNull(message = "Thời gian dự kiến không được để trống")
        @Min(value = 1, message = "Thời gian dự kiến tối thiểu 1 giờ")
        Integer estimatedHours,

        Boolean active
) {}
