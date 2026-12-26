package com.example.paymentservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PaymentConfirmRequest(
        @NotBlank(message = "Phương thức thanh toán không được để trống")
        @Pattern(regexp = "^(COD|BANK_TRANSFER|EWALLET)$", message = "Phương thức thanh toán chỉ nhận COD, BANK_TRANSFER hoặc EWALLET")
        String paymentMethod,

        @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
        String note
) {}
