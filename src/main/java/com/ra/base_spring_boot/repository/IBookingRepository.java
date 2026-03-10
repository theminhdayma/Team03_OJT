package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.dto.resp.RevenueStatsResponse;
import com.ra.base_spring_boot.dto.resp.TicketSalesStatsResponse;
import com.ra.base_spring_boot.model.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IBookingRepository extends JpaRepository<Booking, Long> {
    @Query("SELECT b FROM Booking b WHERE b.isDeleted = false")
    Page<Booking> findAllActive(Pageable pageable);
    @Query("SELECT b FROM Booking b WHERE (b.totalSeat BETWEEN :after AND :before) AND b.isDeleted = false")
    Page<Booking> findByTotalSeatBetween(@Param("after") Integer totalSeatAfter, @Param("before") Integer totalSeatBefore, Pageable pageable);
    @Query("SELECT b FROM Booking b WHERE (b.totalPriceMovie BETWEEN :after AND :before) AND b.isDeleted = false")
    Page<Booking> findByTotalPriceMovieBetween(@Param("after") Double totalPriceMovieAfter, @Param("before") Double totalPriceMovieBefore, Pageable pageable);

    @Query("SELECT COALESCE(SUM(b.totalSeat), 0L) " +
            "FROM Booking b " +
            "JOIN b.payment p " +
            "WHERE b.isDeleted = false AND p.paymentStatus = 'COMPLETED' AND b.createdAt BETWEEN :startDate AND :endDate")
    Long countTotalTicketsSold(@Param("startDate") LocalDateTime startDate,
                               @Param("endDate") LocalDateTime endDate);

    @Query("SELECT new com.ra.base_spring_boot.dto.resp.TicketSalesStatsResponse(" +
            "CAST(COALESCE(SUM(b.totalSeat), 0L) AS long), t.id, t.name, null, null) " +
            "FROM Booking b " +
            "JOIN b.payment p " +
            "JOIN b.showTime s " +
            "JOIN s.screen sc " +
            "JOIN sc.theater t " +
            "WHERE b.isDeleted = false AND p.paymentStatus = 'COMPLETED' AND b.createdAt BETWEEN :startDate AND :endDate " +
            "GROUP BY t.id, t.name")
    List<TicketSalesStatsResponse> countTicketsSoldByTheater(@Param("startDate") LocalDateTime startDate,
                                                             @Param("endDate") LocalDateTime endDate);

    @Query("SELECT new com.ra.base_spring_boot.dto.resp.TicketSalesStatsResponse(" +
            "CAST(COALESCE(SUM(b.totalSeat), 0L) AS long), null, null, m.id, m.title) " +
            "FROM Booking b " +
            "JOIN b.payment p " +
            "JOIN b.showTime s " +
            "JOIN s.movie m " +
            "WHERE b.isDeleted = false AND p.paymentStatus = 'COMPLETED' AND b.createdAt BETWEEN :startDate AND :endDate " +
            "GROUP BY m.id, m.title")
    List<TicketSalesStatsResponse> countTicketsSoldByMovie(@Param("startDate") LocalDateTime startDate,
                                                           @Param("endDate") LocalDateTime endDate);

    @Query("SELECT new com.ra.base_spring_boot.dto.resp.TicketSalesStatsResponse(" +
            "CAST(COALESCE(SUM(b.totalSeat), 0L) AS long), t.id, t.name, m.id, m.title) " +
            "FROM Booking b " +
            "JOIN b.payment p " +
            "JOIN b.showTime s " +
            "JOIN s.screen sc " +
            "JOIN sc.theater t " +
            "JOIN s.movie m " +
            "WHERE b.isDeleted = false AND p.paymentStatus = 'COMPLETED' " +
            "AND t.id = :theaterId AND m.id = :movieId " +
            "AND b.createdAt BETWEEN :startDate AND :endDate " +
            "GROUP BY t.id, t.name, m.id, m.title")
    List<TicketSalesStatsResponse> countTicketsSoldByTheaterAndMovie(@Param("theaterId") Long theaterId,
                                                                     @Param("movieId") Long movieId,
                                                                     @Param("startDate") LocalDateTime startDate,
                                                                     @Param("endDate") LocalDateTime endDate);

    @Query("SELECT new com.ra.base_spring_boot.dto.resp.RevenueStatsResponse(" +
            "t.id, t.name, null, null, CAST(COALESCE(SUM(b.totalPriceMovie), 0.0) AS double)) " +
            "FROM Booking b " +
            "JOIN b.payment p " +
            "JOIN b.showTime s " +
            "JOIN s.screen sc " +
            "JOIN sc.theater t " +
            "WHERE b.isDeleted = false AND p.paymentStatus = 'COMPLETED' AND b.createdAt BETWEEN :startDate AND :endDate " +
            "GROUP BY t.id, t.name")
    List<RevenueStatsResponse> findRevenueByTheater(@Param("startDate") LocalDateTime startDate,
                                                    @Param("endDate") LocalDateTime endDate);

    @Query("SELECT new com.ra.base_spring_boot.dto.resp.RevenueStatsResponse(" +
            "null, null, m.id, m.title, CAST(COALESCE(SUM(b.totalPriceMovie), 0.0) AS double)) " +
            "FROM Booking b " +
            "JOIN b.payment p " +
            "JOIN b.showTime s " +
            "JOIN s.movie m " +
            "WHERE b.isDeleted = false AND p.paymentStatus = 'COMPLETED' AND b.createdAt BETWEEN :startDate AND :endDate " +
            "GROUP BY m.id, m.title")
    List<RevenueStatsResponse> findRevenueByMovie(@Param("startDate") LocalDateTime startDate,
                                                  @Param("endDate") LocalDateTime endDate);

    @Query("SELECT new com.ra.base_spring_boot.dto.resp.RevenueStatsResponse(" +
            "t.id, t.name, m.id, m.title, CAST(COALESCE(SUM(b.totalPriceMovie), 0.0) AS double)) " +
            "FROM Booking b " +
            "JOIN b.payment p " +
            "JOIN b.showTime s " +
            "JOIN s.screen sc " +
            "JOIN sc.theater t " +
            "JOIN s.movie m " +
            "WHERE b.isDeleted = false AND p.paymentStatus = 'COMPLETED' " +
            "AND t.id = :theaterId AND m.id = :movieId " +
            "AND b.createdAt BETWEEN :startDate AND :endDate " +
            "GROUP BY t.id, t.name, m.id, m.title")
    List<RevenueStatsResponse> findRevenueByTheaterAndMovie(@Param("theaterId") Long theaterId,
                                                            @Param("movieId") Long movieId,
                                                            @Param("startDate") LocalDateTime startDate,
                                                            @Param("endDate") LocalDateTime endDate);

}