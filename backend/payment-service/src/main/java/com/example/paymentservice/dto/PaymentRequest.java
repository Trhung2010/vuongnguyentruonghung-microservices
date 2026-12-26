package com.example.paymentservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PaymentRequest(
        @NotNull(message = "Mã đơn giao hàng không được để trống")
        @Positive(message = "Mã đơn giao hàng phải lớn hơn 0")
        Long deliveryId,

        @Pattern(regexp = "^(COD|BANK_TRANSFER|EWALLET)$", message = "Phương thức thanh toán chỉ nhận COD, BANK_TRANSFER hoặc EWALLET")
        String paymentMethod,

        @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
        String note
) {}
