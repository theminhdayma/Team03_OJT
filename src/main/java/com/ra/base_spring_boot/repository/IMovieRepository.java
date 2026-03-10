package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface IMovieRepository extends JpaRepository<Movie, Long>,JpaSpecificationExecutor<Movie> {
    Page<Movie> findByReleaseDateBefore(LocalDateTime now, Pageable pageable, Specification<Movie> spec);

    Page<Movie> findByReleaseDateAfter(LocalDateTime now, Pageable pageable);

    @Query("SELECT m FROM Movie m " +
            "WHERE m.isDeleted = false AND m.releaseDate <= CURRENT_TIMESTAMP")
    List<Movie> findNowShowing();

    @Query("SELECT m FROM Movie m " +
            "WHERE m.isDeleted = false AND m.releaseDate > CURRENT_TIMESTAMP")
    List<Movie> findUpcoming();

    boolean existsByTitle(String title);
}
