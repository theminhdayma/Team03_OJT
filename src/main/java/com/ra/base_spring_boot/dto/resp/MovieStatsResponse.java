package com.ra.base_spring_boot.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class MovieStatsResponse {
    private Long movieId;
    private String movieTitle;
    private Long totalTicketsSold;
    private Double totalRevenue;
}