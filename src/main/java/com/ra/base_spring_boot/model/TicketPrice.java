package com.ra.base_spring_boot.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ra.base_spring_boot.model.base.BaseObject;
import com.ra.base_spring_boot.model.constants.MovieType;
import com.ra.base_spring_boot.model.constants.SeatType;
import jakarta.persistence.*;
import lombok.*;

import java.sql.Time;
import java.time.LocalDateTime;

@Entity
@Table(name = "ticket_prices")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class TicketPrice extends BaseObject {

    @Enumerated(EnumType.STRING)
    @Column(name = "type_seat")
    private SeatType typeSeat;
    @Enumerated(EnumType.STRING)
    @Column(name = "type_movie")
    private MovieType typeMovie;
    @Column(name = "price", nullable = false)
    private Double price;
    @Column(name = "type_day")
    private Boolean typeDay;
    @Column(name = "start_time", columnDefinition = "TIME")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm:ss")
    private Time startTime;
    @Column(name = "end_time", columnDefinition = "TIME")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm:ss")
    private Time endTime;
    @Column(name = "is_deleted", columnDefinition = "bit default 0")
    private Boolean isDeleted;
    @Column(name = "deleted_at")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
    private LocalDateTime deletedAt;
}
