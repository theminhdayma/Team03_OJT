package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.TicketPrice;
import com.ra.base_spring_boot.model.constants.MovieType;
import com.ra.base_spring_boot.model.constants.SeatType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.sql.Time;
import java.util.Optional;

@Repository
public interface ITicketPriceRepository extends JpaRepository<TicketPrice, Long> {
    Page<TicketPrice> findByTypeSeatAndTypeMovie(SeatType typeSeat, MovieType typeMovie, Pageable pageable);
    @Query("""
        SELECT t FROM TicketPrice t 
        WHERE t.typeSeat = :seatType 
          AND t.typeMovie = :movieType 
          AND t.isDeleted = false 
          AND t.startTime <= :time 
          AND t.endTime >= :time
        """)
    TicketPrice findValidTicketPrice(@Param("seatType") SeatType seatType,
                                     @Param("movieType") MovieType movieType,
                                     @Param("time") LocalTime time);

    @Query("SELECT t FROM TicketPrice t WHERE t.id = :id AND t.isDeleted = false")
    Optional<TicketPrice> findByIdAndIsDeletedFalse(@Param("id") Long id);

    @Query("select case when count(t) > 0 then true else false end from TicketPrice t where t.typeSeat = :typeSeat and t.typeMovie = :typeMovie and t.typeDay = :typeDay and t.isDeleted = false and t.startTime < :endTime and t.endTime > :startTime")
    boolean existsOverlapping(@Param("typeSeat") SeatType typeSeat, @Param("typeMovie") MovieType typeMovie, @Param("typeDay") Boolean typeDay, @Param("endTime") Time endTime, @Param("startTime") Time startTime);

    @Query("select case when count(t) > 0 then true else false end from TicketPrice t where t.typeSeat = :typeSeat and t.typeMovie = :typeMovie and t.typeDay = :typeDay and t.isDeleted = false and t.startTime < :endTime and t.endTime > :startTime and t.id <> :id")
    boolean existsOverlappingExcludingId(@Param("typeSeat") SeatType typeSeat, @Param("typeMovie") MovieType typeMovie, @Param("typeDay") Boolean typeDay, @Param("endTime") Time endTime, @Param("startTime") Time startTime, @Param("id") Long id);

    Page<TicketPrice> findAll(Specification<TicketPrice> spec, Pageable pageable);

    @Query("""
        SELECT t FROM TicketPrice t
        WHERE t.typeSeat = :seatType
        AND t.typeMovie = :movieType
        AND t.typeDay = :typeDay
        AND t.isDeleted = false
        AND t.startTime <= :time
        AND t.endTime >= :time
    """)
    TicketPrice findValidTicketPriceByDayType(@Param("seatType") SeatType seatType,
                                              @Param("movieType") MovieType movieType,
                                              @Param("typeDay") Boolean typeDay,
                                              @Param("time") LocalTime time);
}