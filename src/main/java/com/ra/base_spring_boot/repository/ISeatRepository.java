package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.dto.resp.SeatResponse;
import com.ra.base_spring_boot.model.Seat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ISeatRepository extends JpaRepository<Seat, Long>, JpaSpecificationExecutor<Seat> {
    @Query("SELECT s FROM Seat s WHERE s.seatNumber = :seatNumber AND s.screen.id = :screenId AND s.isDeleted = false AND s.screen.isDeleted = false")
    Optional<Seat> findBySeatNumberAndScreenId(@Param("seatNumber") String seatNumber, @Param("screenId") Long screenId);

    @Query("SELECT s FROM Seat s WHERE s.id = :id AND s.isDeleted = false AND s.screen.isDeleted = false")
    Optional<Seat> findById(@Param("id") Long id);

    Page<Seat> findAll(Pageable pageable);

    boolean existsBySeatNumberContainingIgnoreCase(String seatNumber);

    Page<Seat> findBySeatNumberContainingIgnoreCaseAndIsDeletedFalse(String seatNumber, Pageable pageable);

    Page<Seat> findByScreen_IdAndIsDeletedFalse(Long screenId, Pageable pageable);
}
