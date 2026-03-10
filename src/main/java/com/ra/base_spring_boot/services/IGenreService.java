package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.req.GenreRequestDTO;
import com.ra.base_spring_boot.dto.req.MoviePatchDTO;
import com.ra.base_spring_boot.dto.req.MovieRequestDTO;
import com.ra.base_spring_boot.dto.resp.MovieResponse;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.model.Genre;
import com.ra.base_spring_boot.model.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;


public interface IGenreService {
    Genre findById(Long id);
    Genre save(GenreRequestDTO dto);
    PagedResponse<Genre> findAll(int page,String name,String sortBy,String direction);
    Genre update(Long id ,GenreRequestDTO dto);
    void delete(Long id);
}
