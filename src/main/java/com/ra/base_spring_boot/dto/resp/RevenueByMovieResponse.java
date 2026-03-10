package com.ra.base_spring_boot.dto.resp;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RevenueByMovieResponse {
    private String movieTitle;
    private Number movieRevenue;
}