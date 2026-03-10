package com.ra.base_spring_boot.dto.req;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class BookingDto {
    @NotNull(message = "Show time ID cannot be null")
    private Long showTimeId;
    @NotNull(message = "Seat IDs cannot be null")
    private List<Long> seatIds;
    private String discountCode;
    private String rewardCode;
    @NotNull(message = "Provider ID cannot be null")
    private Long paymentProviderId;
}
