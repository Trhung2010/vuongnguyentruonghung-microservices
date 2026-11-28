package com.example.customerservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CustomerAddressRequest(
        @NotNull(message = "Mã khách hàng không được để trống")
        @Positive(message = "Mã khách hàng phải lớn hơn 0")
        Long customerId,

        @Size(max = 50, message = "Nhãn địa chỉ tối đa 50 ký tự")
        String label,

        @NotBlank(message = "Tên người liên hệ không được để trống")
        @Size(max = 120, message = "Tên người liên hệ tối đa 120 ký tự")
        String recipientName,

        @NotBlank(message = "Số điện thoại liên hệ không được để trống")
        @Pattern(regexp = "^0\\d{9,10}$", message = "Số điện thoại phải bắt đầu bằng 0 và gồm 10–11 chữ số")
        String recipientPhone,

        @NotBlank(message = "Địa chỉ chi tiết không được để trống")
        @Size(max = 255, message = "Địa chỉ chi tiết tối đa 255 ký tự")
        String streetAddress,

        @Size(max = 100, message = "Phường/Xã tối đa 100 ký tự")
        String ward,

        @Size(max = 100, message = "Quận/Huyện tối đa 100 ký tự")
        String district,

        @NotBlank(message = "Tỉnh/Thành phố không được để trống")
        @Size(max = 100, message = "Tỉnh/Thành phố tối đa 100 ký tự")
        String city,

        Boolean isDefault
) {}
