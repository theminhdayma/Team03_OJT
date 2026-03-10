package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.Banner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IBannerRepository extends JpaRepository<Banner, Long> {
    @Query("SELECT b FROM Banner b WHERE b.id = :id AND b.isDeleted = false")
    Optional<Banner> findById(@Param("id") Long id);
    @Query("SELECT b FROM Banner b WHERE b.isDeleted = false")
    Page<Banner> findAllActive(Pageable pageable);
    boolean existsByPositionContainingIgnoreCase(String position);
    Page<Banner> findByPositionContainingIgnoreCaseAndIsDeletedFalse(String position, Pageable pageable);
}
