package com.ra.base_spring_boot.services;


import com.ra.base_spring_boot.dto.resp.NewsFestivalStatsResponse;
import com.ra.base_spring_boot.dto.resp.RevenueStatsResponse;
import com.ra.base_spring_boot.dto.resp.TicketSalesStatsResponse;

import java.time.LocalDateTime;
import java.util.List;

public interface IStatisticsService {
    TicketSalesStatsResponse getTotalTicketsSold(LocalDateTime startDate, LocalDateTime endDate);
    List<TicketSalesStatsResponse> getTicketsSoldByTheater(LocalDateTime startDate, LocalDateTime endDate);
    List<TicketSalesStatsResponse> getTicketsSoldByMovie(LocalDateTime startDate, LocalDateTime endDate);
    TicketSalesStatsResponse getTicketsSoldByTheaterAndMovie(Long theaterId, Long movieId, LocalDateTime startDate, LocalDateTime endDate);
    NewsFestivalStatsResponse getNewsAndFestivalStats(LocalDateTime startDate, LocalDateTime endDate);
    List<RevenueStatsResponse> getRevenueByTheater(LocalDateTime startDate, LocalDateTime endDate);
    List<RevenueStatsResponse> getRevenueByMovie(LocalDateTime startDate, LocalDateTime endDate);
    RevenueStatsResponse getRevenueByTheaterAndMovie(Long theaterId, Long movieId, LocalDateTime startDate, LocalDateTime endDate);
}