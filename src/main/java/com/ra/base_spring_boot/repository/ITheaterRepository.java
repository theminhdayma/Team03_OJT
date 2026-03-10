package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.Theater;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ITheaterRepository extends JpaRepository<Theater, Long> {
    @Query("SELECT t FROM Theater t WHERE t.id = :id AND t.isDeleted = false")
    Optional<Theater> findById(@Param("id") Long id);
    @Query("SELECT t FROM Theater t WHERE t.isDeleted = false")
    Page<Theater> findAllActive(Pageable pageable);
    boolean existsByNameContainingIgnoreCase(String name);
    Page<Theater> findByNameContainingIgnoreCaseAndIsDeletedFalse(String name, Pageable pageable);
}