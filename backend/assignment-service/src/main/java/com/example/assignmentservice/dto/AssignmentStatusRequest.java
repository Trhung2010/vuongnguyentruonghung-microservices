package com.example.assignmentservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AssignmentStatusRequest(
        @NotBlank(message = "Trạng thái không được để trống")
        @Pattern(
                regexp = "^(WAITING_ASSIGNMENT|ASSIGNED|IN_TRANSIT|COMPLETED|CANCELLED)$",
                message = "Trạng thái phân công không hợp lệ"
        )
        String status
) {}
