package com.ra.base_spring_boot.dto.req;

import com.ra.base_spring_boot.model.constants.MovieType;
import com.ra.base_spring_boot.model.constants.SeatType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Time;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketPriceCreateRequest {
    @NotNull(message = "Seat type cannot be null")
    private SeatType typeSeat;
    @NotNull(message = "Movie type cannot be null")
    private MovieType typeMovie;
    @Min(value = 0, message = "Price must be at least 0")
    private Double price;
    @NotNull(message = "Type day cannot be null")
    private Boolean typeDay;

    @NotNull(message = "Start time cannot be null")
    @Schema(type = "string", pattern = "HH:mm:ss", example = "09:00:00")
    private Time startTime;

    @NotNull(message = "End time cannot be null")
    @Schema(type = "string", pattern = "HH:mm:ss", example = "23:00:00")
    private Time endTime;
}