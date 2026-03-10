package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.resp.NewsFestivalStatsResponse;
import com.ra.base_spring_boot.dto.resp.RevenueStatsResponse;
import com.ra.base_spring_boot.dto.resp.TicketSalesStatsResponse;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.repository.IBookingRepository;
import com.ra.base_spring_boot.repository.IFestivalRepository;
import com.ra.base_spring_boot.repository.INewsRepository;
import com.ra.base_spring_boot.services.IStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements IStatisticsService {
    private final IBookingRepository bookingRepository;
    private final INewsRepository newsRepository;
    private final IFestivalRepository festivalRepository;

    @Override
    public TicketSalesStatsResponse getTotalTicketsSold(LocalDateTime startDate, LocalDateTime endDate) {
        validateDates(startDate, endDate);
        Long totalTickets = bookingRepository.countTotalTicketsSold(startDate, endDate);
        return new TicketSalesStatsResponse(totalTickets, null, null, null, null);
    }

    @Override
    public List<TicketSalesStatsResponse> getTicketsSoldByTheater(LocalDateTime startDate, LocalDateTime endDate) {
        validateDates(startDate, endDate);
        return bookingRepository.countTicketsSoldByTheater(startDate, endDate);
    }

    @Override
    public List<TicketSalesStatsResponse> getTicketsSoldByMovie(LocalDateTime startDate, LocalDateTime endDate) {
        validateDates(startDate, endDate);
        return bookingRepository.countTicketsSoldByMovie(startDate, endDate);
    }

    @Override
    public TicketSalesStatsResponse getTicketsSoldByTheaterAndMovie(Long theaterId, Long movieId, LocalDateTime startDate, LocalDateTime endDate) {
        validateDates(startDate, endDate);
        validateId(theaterId, "Theater ID must be a valid number");
        validateId(movieId, "Movie ID must be a valid number");
        List<TicketSalesStatsResponse> stats = bookingRepository.countTicketsSoldByTheaterAndMovie(theaterId, movieId, startDate, endDate);
        return stats.isEmpty() ? new TicketSalesStatsResponse(0L, theaterId, null, movieId, null) : stats.get(0);
    }

    @Override
    public NewsFestivalStatsResponse getNewsAndFestivalStats(LocalDateTime startDate, LocalDateTime endDate) {
        validateDates(startDate, endDate);
        LocalDateTime now = LocalDateTime.now();
        Long totalNews = newsRepository.countNewsPosted(startDate, endDate);
        Long totalFestivals = festivalRepository.countFestivalsPosted(startDate, endDate);
        Long expiredFestivals = festivalRepository.countExpiredFestivals(now, startDate, endDate);
        Long upcomingFestivals = festivalRepository.countUpcomingFestivals(now, startDate, endDate);
        return new NewsFestivalStatsResponse(totalNews, totalFestivals, expiredFestivals, upcomingFestivals);
    }

    @Override
    public List<RevenueStatsResponse> getRevenueByTheater(LocalDateTime startDate, LocalDateTime endDate) {
        validateDates(startDate, endDate);
        return bookingRepository.findRevenueByTheater(startDate, endDate);
    }

    @Override
    public List<RevenueStatsResponse> getRevenueByMovie(LocalDateTime startDate, LocalDateTime endDate) {
        validateDates(startDate, endDate);
        return bookingRepository.findRevenueByMovie(startDate, endDate);
    }

    @Override
    public RevenueStatsResponse getRevenueByTheaterAndMovie(Long theaterId, Long movieId, LocalDateTime startDate, LocalDateTime endDate) {
        validateDates(startDate, endDate);
        validateId(theaterId, "Theater ID must be a valid number");
        validateId(movieId, "Movie ID must be a valid number");
        List<RevenueStatsResponse> stats = bookingRepository.findRevenueByTheaterAndMovie(theaterId, movieId, startDate, endDate);
        return stats.isEmpty() ? new RevenueStatsResponse(theaterId, null, movieId, null, 0.0) : stats.get(0);
    }

    private void validateDates(LocalDateTime startDate, LocalDateTime endDate) {
        if (startDate == null) {
            throw new HttpBadRequest("Start date is required");
        }
        if (endDate == null) {
            throw new HttpBadRequest("End date is required");
        }
        if (startDate.isAfter(endDate)) {
            throw new HttpBadRequest("Start date must be before end date");
        }
    }

    private void validateId(Long id, String message) {
        if (id == null || id <= 0) {
            throw new HttpBadRequest(message);
        }
    }
}