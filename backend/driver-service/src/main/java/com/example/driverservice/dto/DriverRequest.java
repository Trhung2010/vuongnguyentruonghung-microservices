package com.example.driverservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DriverRequest(
        @NotBlank(message = "Họ tên tài xế không được để trống")
        @Size(max = 120, message = "Họ tên tối đa 120 ký tự")
        String fullName,

        @NotBlank(message = "Số điện thoại không được để trống")
        @Pattern(regexp = "^0\\d{9,10}$", message = "Số điện thoại phải bắt đầu bằng 0 và gồm 10–11 chữ số")
        String phone,

        @NotBlank(message = "Số GPLX không được để trống")
        @Size(max = 40, message = "Số GPLX tối đa 40 ký tự")
        String licenseNumber,

        @NotBlank(message = "Loại phương tiện không được để trống")
        @Pattern(regexp = "^(MOTORBIKE|VAN|TRUCK)$", message = "Loại phương tiện chỉ nhận MOTORBIKE, VAN hoặc TRUCK")
        String vehicleType,

        @NotBlank(message = "Biển số xe không được để trống")
        @Size(max = 20, message = "Biển số xe tối đa 20 ký tự")
        String vehiclePlate,

        @NotBlank(message = "Khu vực hoạt động không được để trống")
        @Size(max = 100, message = "Khu vực tối đa 100 ký tự")
        String zone,

        @Pattern(regexp = "^(AVAILABLE|BUSY|INACTIVE)$", message = "Trạng thái chỉ nhận AVAILABLE, BUSY hoặc INACTIVE")
        String status
) {}
