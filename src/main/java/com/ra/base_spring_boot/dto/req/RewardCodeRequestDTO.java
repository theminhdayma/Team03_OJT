package com.ra.base_spring_boot.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RewardCodeRequestDTO {
    @NotNull(message = "Percentage cannot be null")
    @Min(value = 1, message = "Percentage must be at least 1")
    private Double percentage;

    @NotNull(message = "User ID cannot be null")
    private Long userId;

    @NotNull(message = "Expiration date cannot be null")
    @Schema(type = "string", pattern = "dd-MM-yyyy HH:mm:ss", example = "24-09-2025 00:19:11")
    private String expirationDate;
}