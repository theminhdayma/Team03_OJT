package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.Festival;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface IFestivalRepository extends JpaRepository<Festival, Long> {
    Page<Festival> findByStartTimeBeforeAndEndTimeAfterAndIsDeletedFalse(LocalDateTime now1, LocalDateTime now2, Pageable pageable);
    Optional<Festival> findByTitle(String title);
    Optional<Festival> findByIdAndIsDeletedFalse(Long id);
    Page<Festival> findByTitleContainingIgnoreCaseAndIsDeletedFalse(String title, Pageable pageable);


    @Query("SELECT COUNT(f) FROM Festival f WHERE f.isDeleted = false AND f.startTime BETWEEN :startDate AND :endDate")
    Long countFestivalsPosted(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(f) FROM Festival f WHERE f.isDeleted = false AND f.endTime < :now AND f.startTime BETWEEN :startDate AND :endDate")
    Long countExpiredFestivals(@Param("now") LocalDateTime now, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(f) FROM Festival f WHERE f.isDeleted = false AND f.startTime > :now AND f.startTime BETWEEN :startDate AND :endDate")
    Long countUpcomingFestivals(@Param("now") LocalDateTime now, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}