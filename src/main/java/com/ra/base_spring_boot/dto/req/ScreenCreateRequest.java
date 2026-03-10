package com.ra.base_spring_boot.dto.req;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScreenCreateRequest {
    @NotBlank(message = "Name cannot be blank")
    private String name;
    @Min(value = 1, message = "Seating capacity must be at least 1")
    private Integer seatingCapacity;
    @NotNull(message = "Cinema ID cannot be empty")
    private Long theaterId;
    @NotBlank(message = "Seat layout cannot be blank")
    private String seatLayout;
}