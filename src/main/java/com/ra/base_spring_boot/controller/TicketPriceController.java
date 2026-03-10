package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.ResponseWrapper;
import com.ra.base_spring_boot.dto.req.TicketPriceCreateRequest;
import com.ra.base_spring_boot.dto.req.TicketPriceRequestDTO;
import com.ra.base_spring_boot.dto.req.TicketPriceUpdateRequest;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.dto.resp.TicketPriceResponse;
import com.ra.base_spring_boot.model.TicketPrice;
import com.ra.base_spring_boot.model.constants.MovieType;
import com.ra.base_spring_boot.model.constants.SeatType;
import com.ra.base_spring_boot.services.ITicketPriceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ticket-prices")
@RequiredArgsConstructor
public class TicketPriceController {

    private final ITicketPriceService ticketPriceService;

    @GetMapping
    public ResponseEntity<ResponseWrapper<PagedResponse<TicketPriceResponse>>> getAllTicketPrices(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String[] sort) {

        Sort.Direction direction = Sort.Direction.fromString(sort[1]);
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));

        PagedResponse<TicketPriceResponse> pagedResponse = ticketPriceService.findAllPaged(keyword, pageable);

        return ResponseEntity.ok(ResponseWrapper.<PagedResponse<TicketPriceResponse>>builder()
                .status(HttpStatus.OK)
                .code(HttpStatus.OK.value())
                .data(pagedResponse)
                .message("List of ticket prices")
                .build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseWrapper<TicketPriceResponse>> getTicketPriceById(@PathVariable Long id) {
        TicketPriceResponse ticketPrice = ticketPriceService.findById(id);
        return ResponseEntity.ok(ResponseWrapper.<TicketPriceResponse>builder()
                .status(HttpStatus.OK)
                .code(HttpStatus.OK.value())
                .data(ticketPrice)
                .message("Ticket price with ID = " + id)
                .build());
    }

    @PostMapping
    public ResponseEntity<ResponseWrapper<TicketPriceResponse>> createTicketPrice(@Valid @RequestBody TicketPriceCreateRequest ticketPriceRequest) {
        TicketPriceResponse createdTicketPrice = ticketPriceService.create(ticketPriceRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(ResponseWrapper.<TicketPriceResponse>builder()
                .status(HttpStatus.CREATED)
                .code(HttpStatus.CREATED.value())
                .data(createdTicketPrice)
                .message("Ticket price created successfully")
                .build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseWrapper<TicketPriceResponse>> updateTicketPrice(@PathVariable Long id, @Valid @RequestBody TicketPriceUpdateRequest ticketPriceRequest) {
        TicketPriceResponse updatedTicketPrice = ticketPriceService.update(id, ticketPriceRequest);
        return ResponseEntity.ok(ResponseWrapper.<TicketPriceResponse>builder()
                .status(HttpStatus.OK)
                .code(HttpStatus.OK.value())
                .data(updatedTicketPrice)
                .message("Ticket price updated successfully")
                .build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseWrapper<String>> deleteTicketPrice(@PathVariable Long id) {
        ticketPriceService.softDelete(id);
        return ResponseEntity.ok(ResponseWrapper.<String>builder()
                .status(HttpStatus.OK)
                .code(HttpStatus.OK.value())
                .message("Ticket price soft deleted successfully")
                .build());
    }
}
