package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.ShowTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IShowTimeRepository extends JpaRepository<ShowTime, Long> {

    List<ShowTime> findAllByEndTimeBeforeAndIsDeletedFalse(LocalDateTime now);

    @Query("SELECT s FROM ShowTime s WHERE s.screen.id = :screenId AND s.isDeleted = false " +
            "AND ((:newStart < s.endTime AND :newEnd > s.startTime))")
    List<ShowTime> findOverlappingShowTimes(Long screenId, LocalDateTime newStart, LocalDateTime newEnd);
    boolean existsByScreen_IdAndIsDeletedFalseAndEndTimeAfter(Long screenId, LocalDateTime now);
    Page<ShowTime> findAllByIsDeletedFalse(Pageable pageable);
    List<ShowTime> findAllByStartTimeBetweenAndIsDeletedFalse(LocalDateTime from, LocalDateTime to);

}