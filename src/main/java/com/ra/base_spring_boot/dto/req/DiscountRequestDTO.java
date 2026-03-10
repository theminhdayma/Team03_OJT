package com.ra.base_spring_boot.dto.req;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DiscountRequestDTO {
    @NotBlank(message = "Title can be required")
    private String title;
    @NotBlank(message = "Code can not be required")
    private String code;
    @Min(value = 0, message = "Percentage must be at least 0")
    private Double percentage;

    private LocalDateTime startTime;

    private LocalDateTime endTime;
}
