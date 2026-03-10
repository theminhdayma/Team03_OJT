package com.ra.base_spring_boot.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ra.base_spring_boot.model.base.BaseObject;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "discounts")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Discount extends BaseObject{

    @Column(name = "title", nullable = false, length = 100)
    private String title;

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "percentage", nullable = false)
    @Min(value = 0, message = "Percentage must be at least 0")
    private Double percentage;

    @Column(name = "start_time", columnDefinition = "DateTime DEFAULT CURRENT_TIMESTAMP")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
    private LocalDateTime startTime;

    @Column(name = "end_time", columnDefinition = "DateTime")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
    private LocalDateTime endTime;

    @Column(name = "is_deleted", columnDefinition = "bit default 0")
    private Boolean isDeleted;

    @Column(name = "deleted_at")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
    private LocalDateTime deletedAt;

    @OneToMany(mappedBy = "discount")
    @JsonIgnore
    private List<Booking> bookings;
}