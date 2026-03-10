package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.Screen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IScreenRepository extends JpaRepository<Screen, Long>, JpaSpecificationExecutor<Screen> {
    @Query("SELECT s FROM Screen s WHERE s.name = :name AND s.theater.id = :theaterId AND s.isDeleted = false AND s.theater.isDeleted = false")
    Optional<Screen> findByNameAndTheaterId(@Param("name") String name, @Param("theaterId") Long theaterId);

    @Query("SELECT s FROM Screen s WHERE s.id = :id AND s.isDeleted = false AND s.theater.isDeleted = false")
    Optional<Screen> findById(@Param("id") Long id);
}