package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.dto.resp.RevenueByMovieResponse;
import com.ra.base_spring_boot.model.Booking;
import com.ra.base_spring_boot.model.Payment;
import com.ra.base_spring_boot.model.constants.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IPaymentRepository extends JpaRepository<Payment, Long> {

    @Query("SELECT COALESCE(SUM(p.amount),0) " +
            "FROM Payment p " +
            "WHERE p.paymentStatus = 'COMPLETED' " +
            "AND p.paymentTime BETWEEN :startDate AND :endDate")
    Double totalRevenueInPeriod(@Param("startDate") LocalDateTime startDate,
                                @Param("endDate") LocalDateTime endDate);

    @Query("SELECT new com.ra.base_spring_boot.dto.resp.RevenueByMovieResponse(m.title, COALESCE(SUM(p.amount), 0.0)) " +
            "FROM Payment p " +
            "JOIN p.booking b " +
            "JOIN b.showTime st " +
            "JOIN st.movie m " +
            "WHERE p.paymentStatus = 'COMPLETED' " +
            "AND p.paymentTime BETWEEN :startDate AND :endDate " +
            "GROUP BY m.title")
    List<RevenueByMovieResponse> revenueByMovieInPeriod(@Param("startDate") LocalDateTime startDate,
                                                        @Param("endDate") LocalDateTime endDate);
    Payment findByBooking(Booking booking);

    @Query("SELECT p FROM Payment p WHERE p.paymentStatus = 'PENDING' AND p.booking.createdAt < :beforeTime")
    List<Payment> findByPaymentStatusAndCreatedAtBefore(@Param("beforeTime") LocalDateTime beforeTime);
}
