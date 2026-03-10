package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.ResponseWrapper;
import com.ra.base_spring_boot.dto.req.BookingDto;
import com.ra.base_spring_boot.dto.req.BookingFilterDTO;
import com.ra.base_spring_boot.model.Booking;
import com.ra.base_spring_boot.model.constants.PaymentStatus;
import com.ra.base_spring_boot.services.IBookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/bookings")
public class BookingController {

    private final IBookingService bookingService;

    @GetMapping
    public ResponseEntity<?> getBookings(@RequestParam(defaultValue = "1") int page,
                                         @RequestParam(defaultValue = "id") String sort,
                                         @RequestParam(defaultValue = "asc") String dir,
                                         @Valid @ModelAttribute BookingFilterDTO filter) {
        return ResponseEntity.ok(
                ResponseWrapper.builder()
                        .status(HttpStatus.OK)
                        .code(200)
                        .data(bookingService.getBookings(page, sort, dir, filter))
                        .message("Bookings retrieved successfully")
                        .build()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getBookingById(@PathVariable Long id) {
        return ResponseEntity.ok(
                ResponseWrapper.builder()
                        .status(HttpStatus.OK)
                        .code(200)
                        .data(bookingService.getBookingById(id))
                        .message("Booking retrieved successfully")
                        .build()
        );
    }

    @PostMapping
    public ResponseEntity<?> createBooking(@Valid @RequestBody BookingDto bookingDto) {
        Booking booking = bookingService.createBooking(bookingDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ResponseWrapper.builder()
                        .status(HttpStatus.CREATED)
                        .code(201)
                        .data(booking)
                        .message("Booking created successfully")
                        .build()
        );
    }

    @PostMapping("/{id}/confirm-payment")
    public ResponseEntity<?> confirmPayment(@PathVariable Long id) {
        bookingService.confirmPayment(id);
        return ResponseEntity.ok(
                ResponseWrapper.builder()
                        .status(HttpStatus.OK)
                        .code(200)
                        .message("Payment confirmed and seats booked successfully")
                        .build()
        );
    }

    @PutMapping("/{bookingId}/status")
    public ResponseEntity<?> updatePaymentStatus(@PathVariable Long bookingId,
                                                 @RequestParam PaymentStatus paymentStatus) {
        bookingService.changeBookingStatus(bookingId, paymentStatus);
        String msg = paymentStatus == PaymentStatus.COMPLETED
                ? "Booking successful\n"
                : (paymentStatus == PaymentStatus.FAILED ? "Booking failed\n" : "Booking cancelled\n");
        return ResponseEntity.ok(
                ResponseWrapper.builder()
                        .status(HttpStatus.OK)
                        .code(200)
                        .data(msg)
                        .message("Booking status updated successfully")
                        .build()
        );
    }
}
