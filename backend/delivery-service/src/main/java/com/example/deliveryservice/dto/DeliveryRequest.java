package com.example.deliveryservice.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record DeliveryRequest(
        @NotNull(message = "Mã khách hàng không được để trống")
        @Positive(message = "Mã khách hàng phải lớn hơn 0")
        Long customerId,

        Long customerAddressId,

        @NotNull(message = "Loại dịch vụ vận chuyển không được để trống")
        @Positive(message = "Mã loại dịch vụ phải lớn hơn 0")
        Long serviceTypeId,

        @Size(max = 255, message = "Địa chỉ lấy hàng tối đa 255 ký tự")
        String pickupAddress,

        @NotBlank(message = "Tên người nhận không được để trống")
        @Size(max = 120, message = "Tên người nhận tối đa 120 ký tự")
        String receiverName,

        @NotBlank(message = "Số điện thoại người nhận không được để trống")
        @Pattern(regexp = "^0\\d{9,10}$", message = "Số điện thoại người nhận phải bắt đầu bằng 0 và gồm 10–11 chữ số")
        String receiverPhone,

        @NotBlank(message = "Địa chỉ giao hàng không được để trống")
        @Size(max = 255, message = "Địa chỉ giao hàng tối đa 255 ký tự")
        String deliveryAddress,

        @Size(max = 255, message = "Mô tả kiện hàng tối đa 255 ký tự")
        String packageDescription,

        @NotNull(message = "Khối lượng không được để trống")
        @DecimalMin(value = "0.1", message = "Khối lượng tối thiểu 0.1 kg")
        BigDecimal weightKg,

        @NotNull(message = "Tiền thu hộ COD không được để trống")
        @PositiveOrZero(message = "Tiền thu hộ COD phải >= 0")
        BigDecimal codAmount,

        @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
        String note
) {}
