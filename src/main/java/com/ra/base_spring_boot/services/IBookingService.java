package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.req.BookingDto;
import com.ra.base_spring_boot.dto.req.BookingFilterDTO;
import com.ra.base_spring_boot.model.Booking;
import com.ra.base_spring_boot.model.BookingSeat;
import com.ra.base_spring_boot.model.constants.PaymentStatus;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IBookingService {
    Page<Booking> getBookings(int page, String sort, String dir, BookingFilterDTO filter);
    List<BookingSeat> getBookingById(Long id);
    void changeBookingStatus(Long id, PaymentStatus paymentStatus);
    Booking createBooking(BookingDto bookingDto);
    void confirmPayment(Long bookingId);
}
