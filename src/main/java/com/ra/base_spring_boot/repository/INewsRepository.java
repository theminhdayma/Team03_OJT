package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.New;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface INewsRepository extends JpaRepository<New, Long> {
    @Query("SELECT n FROM New n WHERE n.festival.endTime > :now AND LOWER(n.title) LIKE LOWER(CONCAT('%', :title, '%'))")
    Page<New> findByTitleContainingIgnoreCaseAndFestivalActive(@Param("title") String title, @Param("now") LocalDateTime now, Pageable pageable);

    @Query("SELECT n FROM New n WHERE n.festival.endTime > :now")
    Page<New> findAllByFestivalActive(@Param("now") LocalDateTime now, Pageable pageable);

    @Query("SELECT COUNT(n) FROM New n WHERE n.isDeleted = false AND n.createdAt BETWEEN :startDate AND :endDate")
    Long countNewsPosted(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}