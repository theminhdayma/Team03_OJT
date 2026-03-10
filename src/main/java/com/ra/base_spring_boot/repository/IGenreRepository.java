package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface IGenreRepository extends JpaRepository<Genre,Long>, JpaSpecificationExecutor<Genre> {
    boolean existsByGenreNameContaining(String genreName);
}
