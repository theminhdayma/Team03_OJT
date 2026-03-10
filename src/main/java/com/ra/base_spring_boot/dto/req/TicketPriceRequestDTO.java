package com.ra.base_spring_boot.dto.req;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ra.base_spring_boot.model.constants.MovieType;
import com.ra.base_spring_boot.model.constants.SeatType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Time;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TicketPriceRequestDTO {
    @NotNull(message = "Seat type not allowed")
    private SeatType typeSeat;

    @NotNull(message = "Film type cannot be left blank")
    private MovieType typeMovie;

    @NotNull(message = "Ticket price cannot be left blank")
    @Min(value = 0, message = "Ticket price cannot be less than 0")
    private Double price;

    private Boolean typeDay;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
    private Time startTime;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
    private Time endTime;
}