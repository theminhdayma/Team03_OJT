package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.ResponseWrapper;
import com.ra.base_spring_boot.dto.resp.MovieListResponse;
import com.ra.base_spring_boot.dto.resp.RevenueReportResponse;
import com.ra.base_spring_boot.dto.resp.UserStatusResponse;
import com.ra.base_spring_boot.model.constants.MovieShowingType;
import com.ra.base_spring_boot.model.constants.ReportPeriod;
import com.ra.base_spring_boot.model.constants.Status;
import com.ra.base_spring_boot.services.IReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final IReportService reportService;

    @GetMapping("/revenue")
    public ResponseWrapper<RevenueReportResponse> getRevenueReport(
            @RequestParam(value = "period", required = false) ReportPeriod period,
            @RequestParam(value = "start", required = false) LocalDateTime start,
            @RequestParam(value = "end", required = false) LocalDateTime end) {

        RevenueReportResponse report;

        if (start != null && end != null) {
            report = reportService.getRevenueReportByDateRange(start, end);
        } else {
            if (period == null) {
                period = ReportPeriod.MONTH;
            }
            report = reportService.getRevenueReportByPeriod(period);
        }

        return ResponseWrapper.<RevenueReportResponse>builder()
                .status(HttpStatus.OK)
                .code(HttpStatus.OK.value())
                .data(report)
                .message("Revenue report generated successfully")
                .build();
    }

    @GetMapping("/users")
    public ResponseWrapper<UserStatusResponse> getUsersByStatus(
            @RequestParam(value = "status", defaultValue = "ACTIVE") Status status) {

        UserStatusResponse users = reportService.getUsersByStatus(status);
        return ResponseWrapper.<UserStatusResponse>builder()
                .status(HttpStatus.OK)
                .code(HttpStatus.OK.value())
                .data(users)
                .message("Users retrieved successfully")
                .build();
    }

    @GetMapping("/movies")
    public ResponseWrapper<MovieListResponse> getMoviesByType(
            @RequestParam(value = "type", defaultValue = "NOW_SHOWING") MovieShowingType type) {

        MovieListResponse movies = reportService.getMoviesByType(type);
        return ResponseWrapper.<MovieListResponse>builder()
                .status(HttpStatus.OK)
                .code(HttpStatus.OK.value())
                .data(movies)
                .message("Movies retrieved successfully")
                .build();
    }
}
