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
@Table(name = "bookings")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class Booking extends BaseObject {

    @Min(message = "Số lượng ghế không đươc nhỏ hơn 1", value = 1)
    @Column(name = "total_seat", nullable = false)
    private Integer totalSeat;

    @Min(message = "Tổng giá vé không được nhỏ hơn 0", value = 0)
    @Column(name = "total_price_movie", nullable = false)
    private Double totalPriceMovie;

    @Column(name = "created_at", columnDefinition = "DateTime DEFAULT CURRENT_TIMESTAMP")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
    private LocalDateTime createdAt;
    @Column(name = "updated_at", columnDefinition = "DateTime")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
    private LocalDateTime updatedAt;
    @Column(name = "is_deleted", columnDefinition = "bit default 0")
    private Boolean isDeleted;
    @Column(name = "deleted_at")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
    private LocalDateTime deletedAt;

    @ManyToOne
    @JoinColumn(name = "show_time_id", nullable = false)
    private ShowTime showTime;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @OneToMany(mappedBy = "booking")
    @JsonIgnore
    private List<BookingSeat> bookingSeats;

    @OneToOne(mappedBy = "booking")
    @JsonIgnore
    private Payment payment;

    @ManyToOne
    @JoinColumn(name = "discount_id")
    private Discount discount;

    @ManyToOne
    @JoinColumn(name = "reward_code_id")
    private RewardCode rewardCode;
}
