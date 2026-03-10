package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.ResponseWrapper;
import com.ra.base_spring_boot.dto.req.ShowTimeDto;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.model.ShowTime;
import com.ra.base_spring_boot.services.IShowTimeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/showtimes")
@RequiredArgsConstructor
public class ShowTimeController {

    private final IShowTimeService showTimeService;

    @GetMapping
    public ResponseEntity<ResponseWrapper<PagedResponse<ShowTime>>> getAllShowTimes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size,
            @RequestParam(defaultValue = "startTime") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(direction), sortBy));
        PagedResponse<ShowTime> pagedResponse = showTimeService.getAllShowTimes(pageable);

        ResponseWrapper<PagedResponse<ShowTime>> wrapper = ResponseWrapper.<PagedResponse<ShowTime>>builder()
                .status(HttpStatus.OK)
                .code(HttpStatus.OK.value())
                .data(pagedResponse)
                .message("List of showtimes retrieved successfully")
                .build();

        return ResponseEntity.ok(wrapper);
    }

    @GetMapping("/this-week")
    public ResponseEntity<ResponseWrapper<List<ShowTime>>> getShowTimesToEndOfWeek() {
        List<ShowTime> showTimes = showTimeService.getShowTimesToEndOfWeek();
        return ResponseEntity.ok(
                ResponseWrapper.<List<ShowTime>>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(showTimes)
                        .message("Showtimes from today to end of week")
                        .build()
        );
    }

    @PostMapping
    public ResponseEntity<ResponseWrapper<ShowTime>> createShowTime(@Valid @RequestBody ShowTimeDto dto) {
        ShowTime saved = showTimeService.addShowTime(dto);
        ResponseWrapper<ShowTime> response = ResponseWrapper.<ShowTime>builder()
                .status(HttpStatus.CREATED)
                .code(HttpStatus.CREATED.value())
                .data(saved)
                .message("Showtime created successfully")
                .build();
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
