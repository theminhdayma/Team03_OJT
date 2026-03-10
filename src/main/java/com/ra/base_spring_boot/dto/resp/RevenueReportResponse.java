package com.ra.base_spring_boot.dto.resp;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RevenueReportResponse {
    private Double totalRevenue;
    private List<RevenueByMovieResponse> movieRevenues;
}
