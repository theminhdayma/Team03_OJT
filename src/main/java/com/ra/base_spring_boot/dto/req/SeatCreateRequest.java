package com.ra.base_spring_boot.dto.req;

import com.ra.base_spring_boot.model.constants.SeatType;
import com.ra.base_spring_boot.model.constants.StatusSeat;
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
public class SeatCreateRequest {
    @NotBlank(message = "Seat number cannot be blank")
    private String seatNumber;

    @NotNull(message = "Seat type cannot be null")
    private SeatType seatType;

    @NotNull(message = "Screen ID cannot be null")
    private Long screenId;

}
