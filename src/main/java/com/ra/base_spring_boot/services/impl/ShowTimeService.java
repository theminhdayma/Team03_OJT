package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.req.ShowTimeDto;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.dto.resp.Pagination;
import com.ra.base_spring_boot.exception.HttpConflict;
import com.ra.base_spring_boot.exception.HttpNotFound;
import com.ra.base_spring_boot.model.Movie;
import com.ra.base_spring_boot.model.Screen;
import com.ra.base_spring_boot.model.ShowTime;
import com.ra.base_spring_boot.repository.IMovieRepository;
import com.ra.base_spring_boot.repository.IScreenRepository;
import com.ra.base_spring_boot.repository.IShowTimeRepository;
import com.ra.base_spring_boot.services.IShowTimeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShowTimeService implements IShowTimeService {

    private final IShowTimeRepository showTimeRepository;
    private final IMovieRepository movieRepository;
    private final IScreenRepository screenRepository;

    @Override
    public ShowTime addShowTime(ShowTimeDto dto) {
        if (dto.getStartTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Start time cannot be in the past");
        }

        Movie movie = movieRepository.findById(dto.getMovieId())
                .orElseThrow(() -> new HttpNotFound("Movie not found"));

        Screen screen = screenRepository.findById(dto.getScreenId())
                .orElseThrow(() -> new HttpNotFound("Screen not found"));

        LocalDateTime startTime = dto.getStartTime();
        int duration = movie.getDuration();
        LocalDateTime endTime = startTime.plusMinutes(duration);

        List<ShowTime> overlapping = showTimeRepository.findOverlappingShowTimes(
                screen.getId(), startTime, endTime);

        if (!overlapping.isEmpty()) {
            throw new HttpConflict("Time slot overlaps with existing showtime for this screen");
        }

        ShowTime showTime = ShowTime.builder()
                .movie(movie)
                .screen(screen)
                .startTime(startTime)
                .endTime(endTime)
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return showTimeRepository.save(showTime);
    }

    @Override
    public PagedResponse<ShowTime> getAllShowTimes(Pageable pageable) {
        Page<ShowTime> page = showTimeRepository.findAllByIsDeletedFalse(pageable);
        Pagination pagination = new Pagination(
                page.getNumber(),
                page.getSize(),
                page.getTotalPages(),
                page.getTotalElements()
        );
        return new PagedResponse<>(page.getContent(), pagination);
    }
    public void deleteExpiredShowTimes() {
        LocalDateTime now = LocalDateTime.now();
        List<ShowTime> expiredShowTimes = showTimeRepository.findAllByEndTimeBeforeAndIsDeletedFalse(now);
        for (ShowTime st : expiredShowTimes) {
            st.setIsDeleted(true);
            st.setDeletedAt(now);
            showTimeRepository.save(st);
        }
    }

    @Override
    public List<ShowTime> getShowTimesToEndOfWeek() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfToday = today.atStartOfDay();

        int daysToSunday = DayOfWeek.SUNDAY.getValue() - today.getDayOfWeek().getValue();
        LocalDate sunday = today.plusDays(daysToSunday);
        LocalDateTime endOfSunday = sunday.atTime(23, 59, 59);

        return showTimeRepository.findAllByStartTimeBetweenAndIsDeletedFalse(startOfToday, endOfSunday);
    }
}
