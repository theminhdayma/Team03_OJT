package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.ResponseWrapper;
import com.ra.base_spring_boot.dto.req.SeatCreateRequest;
import com.ra.base_spring_boot.dto.req.SeatUpdateRequest;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.dto.resp.SeatResponse;
import com.ra.base_spring_boot.model.Seat;
import com.ra.base_spring_boot.services.ISeatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/seats")
@RequiredArgsConstructor
public class SeatController {
    private final ISeatService seatService;

    @GetMapping
    public ResponseEntity<?> getSeats(@Valid
                                      @RequestParam(defaultValue = "1") int page,
                                      @RequestParam(defaultValue = "id") String sort,
                                      @RequestParam(defaultValue = "asc") String dir,
                                      @RequestParam(required = false) String keyword) {
        return ResponseEntity.ok().body(
                ResponseWrapper.builder()
                        .code(200)
                        .status(HttpStatus.OK)
                        .data(seatService.findAllPaged(keyword, page, dir, sort))
                        .message("List of seats")
                        .build()
        );
    }

    @GetMapping("/screen/{screenId}")
    public ResponseEntity<ResponseWrapper<PagedResponse<SeatResponse>>> getSeatsByScreenId(
            @PathVariable Long screenId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String dir) {

        Pageable pageable = PageRequest.of(page - 1, 10, Sort.by(Sort.Direction.fromString(dir), sort));

        PagedResponse<SeatResponse> seatsByScreenId = seatService.findByScreenId(screenId, pageable);

        return ResponseEntity.ok(ResponseWrapper.<PagedResponse<SeatResponse>>builder()
                .status(HttpStatus.OK)
                .code(HttpStatus.OK.value())
                .data(seatsByScreenId)
                .message("List of seats for screen ID = " + screenId)
                .build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseWrapper<SeatResponse>> getSeatById(@PathVariable Long id) {
        SeatResponse seat = seatService.findById(id);
        return ResponseEntity.ok(ResponseWrapper.<SeatResponse>builder()
                .status(HttpStatus.OK)
                .code(HttpStatus.OK.value())
                .data(seat)
                .message("Seat with ID = " + id)
                .build());
    }

    @PostMapping
    public ResponseEntity<ResponseWrapper<SeatResponse>> createSeat(@Valid @RequestBody SeatCreateRequest seatRequest) {
        SeatResponse createdSeat = seatService.create(seatRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(ResponseWrapper.<SeatResponse>builder()
                .status(HttpStatus.CREATED)
                .code(HttpStatus.CREATED.value())
                .data(createdSeat)
                .message("Seat created successfully")
                .build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseWrapper<SeatResponse>> updateSeat(@PathVariable Long id, @Valid @RequestBody SeatUpdateRequest seatRequest) {
        SeatResponse updatedSeat = seatService.update(id, seatRequest);
        return ResponseEntity.ok(ResponseWrapper.<SeatResponse>builder()
                .status(HttpStatus.OK)
                .code(HttpStatus.OK.value())
                .data(updatedSeat)
                .message("Seat updated successfully")
                .build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseWrapper<String>> deleteSeat(@PathVariable Long id) {
        seatService.softDelete(id);
        return ResponseEntity.ok(ResponseWrapper.<String>builder()
                .status(HttpStatus.OK)
                .code(HttpStatus.OK.value())
                .message("Seat deleted successfully")
                .build());
    }
}
