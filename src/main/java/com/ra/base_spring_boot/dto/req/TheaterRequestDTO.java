package com.ra.base_spring_boot.dto.req;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TheaterRequestDTO {
    @NotBlank(message = "Theater name can be required")
    private String name;
    @NotBlank(message = "Location can not be required")
    private String location;
    @Size(max = 11, message = "Phone number must not exceed 11 characters")
    @Pattern(regexp = "\\d+", message = "Phone number ")
    private String phone;
}
