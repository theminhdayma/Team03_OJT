package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.ResponseWrapper;
import com.ra.base_spring_boot.dto.resp.NewsFestivalStatsResponse;
import com.ra.base_spring_boot.dto.resp.RevenueStatsResponse;
import com.ra.base_spring_boot.dto.resp.TicketSalesStatsResponse;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.services.IStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/statistics")
@RequiredArgsConstructor
public class StatisticsController {
    private final IStatisticsService statisticsService;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private LocalDateTime parseStartDate(String dateStr) {
        try {
            return LocalDate.parse(dateStr, DATE_FORMAT).atStartOfDay();
        } catch (DateTimeParseException e) {
            throw new HttpBadRequest("Invalid date format");
        }
    }

    private LocalDateTime parseEndDate(String dateStr) {
        try {
            return LocalDate.parse(dateStr, DATE_FORMAT).atTime(23, 59, 59);
        } catch (DateTimeParseException e) {
            throw new HttpBadRequest("Invalid date format");
        }
    }

    @GetMapping("/tickets/total")
    public ResponseEntity<ResponseWrapper<TicketSalesStatsResponse>> getTotalTicketsSold(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return ResponseEntity.ok(
                ResponseWrapper.<TicketSalesStatsResponse>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(statisticsService.getTotalTicketsSold(parseStartDate(startDate), parseEndDate(endDate)))
                        .message("Total tickets sold from " + startDate + " to " + endDate)
                        .build()
        );
    }

    @GetMapping("/tickets/theater")
    public ResponseEntity<ResponseWrapper<List<TicketSalesStatsResponse>>> getTicketsSoldByTheater(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return ResponseEntity.ok(
                ResponseWrapper.<List<TicketSalesStatsResponse>>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(statisticsService.getTicketsSoldByTheater(parseStartDate(startDate), parseEndDate(endDate)))
                        .message("Tickets sold by theater from " + startDate + " to " + endDate)
                        .build()
        );
    }

    @GetMapping("/tickets/movie")
    public ResponseEntity<ResponseWrapper<List<TicketSalesStatsResponse>>> getTicketsSoldByMovie(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return ResponseEntity.ok(
                ResponseWrapper.<List<TicketSalesStatsResponse>>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(statisticsService.getTicketsSoldByMovie(parseStartDate(startDate), parseEndDate(endDate)))
                        .build()
        );
    }

    @GetMapping("/tickets/theater/{theaterId}/movie/{movieId}")
    public ResponseEntity<ResponseWrapper<TicketSalesStatsResponse>> getTicketsSoldByTheaterAndMovie(
            @PathVariable Long theaterId,
            @PathVariable Long movieId,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return ResponseEntity.ok(
                ResponseWrapper.<TicketSalesStatsResponse>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(statisticsService.getTicketsSoldByTheaterAndMovie(
                                theaterId, movieId, parseStartDate(startDate), parseEndDate(endDate)))
                        .message("Tickets sold for movie ID " + movieId + " at theater ID " + theaterId +
                                " from " + startDate + " to " + endDate)
                        .build()
        );
    }

    @GetMapping("/news-festivals")
    public ResponseEntity<ResponseWrapper<NewsFestivalStatsResponse>> getNewsAndFestivalStats(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return ResponseEntity.ok(
                ResponseWrapper.<NewsFestivalStatsResponse>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(statisticsService.getNewsAndFestivalStats(parseStartDate(startDate), parseEndDate(endDate)))
                        .message("News and festival stats from " + startDate + " to " + endDate)
                        .build()
        );
    }

    @GetMapping("/revenue/theater")
    public ResponseEntity<ResponseWrapper<List<RevenueStatsResponse>>> getRevenueByTheater(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return ResponseEntity.ok(
                ResponseWrapper.<List<RevenueStatsResponse>>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(statisticsService.getRevenueByTheater(parseStartDate(startDate), parseEndDate(endDate)))
                        .message("Revenue by theater from " + startDate + " to " + endDate)
                        .build()
        );
    }

    @GetMapping("/revenue/movie")
    public ResponseEntity<ResponseWrapper<List<RevenueStatsResponse>>> getRevenueByMovie(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return ResponseEntity.ok(
                ResponseWrapper.<List<RevenueStatsResponse>>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(statisticsService.getRevenueByMovie(parseStartDate(startDate), parseEndDate(endDate)))
                        .message("Revenue by movie from " + startDate + " to " + endDate)
                        .build()
        );
    }

    @GetMapping("/revenue/theater/{theaterId}/movie/{movieId}")
    public ResponseEntity<ResponseWrapper<RevenueStatsResponse>> getRevenueByTheaterAndMovie(
            @PathVariable Long theaterId,
            @PathVariable Long movieId,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return ResponseEntity.ok(
                ResponseWrapper.<RevenueStatsResponse>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(statisticsService.getRevenueByTheaterAndMovie(
                                theaterId, movieId, parseStartDate(startDate), parseEndDate(endDate)))
                        .message("Revenue for movie ID " + movieId + " at theater ID " + theaterId +
                                " from " + startDate + " to " + endDate)
                        .build()
        );
    }
}