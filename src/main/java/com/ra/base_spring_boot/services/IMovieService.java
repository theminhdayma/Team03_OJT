package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.req.MoviePatchDTO;
import com.ra.base_spring_boot.dto.req.MovieRequestDTO;
import com.ra.base_spring_boot.dto.resp.MovieResponse;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.model.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.util.List;

public interface IMovieService {
     Movie findById(Long id);
     PagedResponse<Movie> getNowShowingMovies(int page);
     PagedResponse<Movie> getComingSoonMovies(int page);

     MovieResponse create(MovieRequestDTO movieRequestDTO) throws IOException;
     MovieResponse update(Long id ,MoviePatchDTO moviePatchDTO ) throws IOException;

     PagedResponse<MovieResponse> findAll(String search,int page,String sortBy,String direction);

     void delete(Long id);

}
