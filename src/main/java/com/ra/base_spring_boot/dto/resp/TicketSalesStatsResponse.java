package com.ra.base_spring_boot.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TicketSalesStatsResponse {
    private Long totalTicketsSold;
    private Long theaterId;
    private String theaterName;
    private Long movieId;
    private String movieTitle;
}