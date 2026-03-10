package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.resp.MovieListResponse;
import com.ra.base_spring_boot.dto.resp.RevenueByMovieResponse;
import com.ra.base_spring_boot.dto.resp.RevenueReportResponse;
import com.ra.base_spring_boot.dto.resp.UserStatusResponse;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.Movie;
import com.ra.base_spring_boot.model.User;
import com.ra.base_spring_boot.model.constants.MovieShowingType;
import com.ra.base_spring_boot.model.constants.ReportPeriod;
import com.ra.base_spring_boot.model.constants.Status;
import com.ra.base_spring_boot.repository.IMovieRepository;
import com.ra.base_spring_boot.repository.IPaymentRepository;
import com.ra.base_spring_boot.repository.IUserRepository;
import com.ra.base_spring_boot.services.IReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements IReportService {

    private final IPaymentRepository paymentRepository;
    private final IUserRepository userRepository;
    private final IMovieRepository movieRepository;

    @Override
    public RevenueReportResponse getRevenueReport(LocalDateTime start, LocalDateTime end) {
        if (start.isAfter(end)) {
            throw new HttpBadRequest("Start date must be before end date");
        }
        Double total = paymentRepository.totalRevenueInPeriod(start, end);
        List<RevenueByMovieResponse> list = paymentRepository.revenueByMovieInPeriod(start, end);
        return RevenueReportResponse.builder()
                .totalRevenue(total)
                .movieRevenues(list)
                .build();
    }

    @Override
    public RevenueReportResponse getRevenueReportByPeriod(ReportPeriod period) {
        LocalDateTime start;
        LocalDateTime end;
        LocalDate today = LocalDate.now();

        switch (period) {
            case DAY:
                start = today.atStartOfDay();
                end = today.atTime(LocalTime.MAX);
                break;
            case WEEK:
                LocalDate monday = today.minusDays(today.getDayOfWeek().getValue() - 1);
                start = monday.atStartOfDay();
                end = monday.plusDays(6).atTime(LocalTime.MAX);
                break;
            case MONTH:
                LocalDate firstDayOfMonth = today.withDayOfMonth(1);
                LocalDate lastDayOfMonth = today.withDayOfMonth(today.lengthOfMonth());
                start = firstDayOfMonth.atStartOfDay();
                end = lastDayOfMonth.atTime(LocalTime.MAX);
                break;
            case QUARTER:
                int currentQuarter = (today.getMonthValue() - 1) / 3 + 1;
                int startMonth = 3 * (currentQuarter - 1) + 1;
                LocalDate firstDayOfQuarter = LocalDate.of(today.getYear(), startMonth, 1);
                LocalDate lastDayOfQuarter = firstDayOfQuarter.plusMonths(2).withDayOfMonth(firstDayOfQuarter.plusMonths(2).lengthOfMonth());
                start = firstDayOfQuarter.atStartOfDay();
                end = lastDayOfQuarter.atTime(LocalTime.MAX);
                break;
            case YEAR:
                LocalDate firstDayOfYear = LocalDate.of(today.getYear(), 1, 1);
                LocalDate lastDayOfYear = LocalDate.of(today.getYear(), 12, 31);
                start = firstDayOfYear.atStartOfDay();
                end = lastDayOfYear.atTime(LocalTime.MAX);
                break;
            default:
                throw new HttpBadRequest("Invalid period");
        }
        return getRevenueReport(start, end);
    }

    @Override
    public RevenueReportResponse getRevenueReportByDateRange(LocalDateTime start, LocalDateTime end) {
        if (start.isAfter(end)) {
            throw new HttpBadRequest("Start date must be before end date");
        }
        return getRevenueReport(start, end);
    }


    @Override
    public UserStatusResponse getUsersByStatus(Status status) {
        List<User> users = userRepository.findUsersByStatusExcludingAdmin(status);
        return UserStatusResponse.builder()
                .status(status.name())
                .totalUsers((long) users.size())
                .emails(users.stream().map(User::getEmail).toList())
                .build();
    }

    @Override
    public MovieListResponse getMoviesByType(MovieShowingType type) {
        List<Movie> movies = (type == MovieShowingType.NOW_SHOWING)
                ? movieRepository.findNowShowing()
                : movieRepository.findUpcoming();

        return MovieListResponse.builder()
                .type(type.name())
                .totalMovies((long) movies.size())
                .titles(movies.stream().map(Movie::getTitle).toList())
                .build();
    }
}
