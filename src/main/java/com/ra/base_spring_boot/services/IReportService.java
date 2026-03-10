package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.resp.MovieListResponse;
import com.ra.base_spring_boot.dto.resp.RevenueReportResponse;
import com.ra.base_spring_boot.dto.resp.UserStatusResponse;
import com.ra.base_spring_boot.model.constants.MovieShowingType;
import com.ra.base_spring_boot.model.constants.ReportPeriod;
import com.ra.base_spring_boot.model.constants.Status;

import java.time.LocalDateTime;

public interface IReportService {
    RevenueReportResponse getRevenueReport(LocalDateTime start, LocalDateTime end);
    RevenueReportResponse getRevenueReportByPeriod(ReportPeriod period);

    RevenueReportResponse getRevenueReportByDateRange(LocalDateTime start, LocalDateTime end);
    UserStatusResponse getUsersByStatus(Status status);
    MovieListResponse getMoviesByType(MovieShowingType type);
}

