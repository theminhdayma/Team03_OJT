package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.Booking;
import com.ra.base_spring_boot.model.BookingSeat;
import com.ra.base_spring_boot.model.Seat;
import com.ra.base_spring_boot.model.ShowTime;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IBookingSeatRepository extends JpaRepository<BookingSeat, Long> {
    List<BookingSeat> findByBooking(Booking booking);
    Optional<BookingSeat> findByShowTimeAndSeat(ShowTime showTime, Seat seat);
    List<BookingSeat> findByShowTimeAndSeatIn(ShowTime showTime, List<Seat> seats);
}
