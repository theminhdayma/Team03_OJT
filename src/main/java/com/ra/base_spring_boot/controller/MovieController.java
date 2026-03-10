package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.ResponseWrapper;
import com.ra.base_spring_boot.dto.req.MoviePatchDTO;
import com.ra.base_spring_boot.dto.req.MovieRequestDTO;
import com.ra.base_spring_boot.dto.resp.MovieResponse;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.model.Movie;
import com.ra.base_spring_boot.services.IMovieService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/movies")
@RequiredArgsConstructor
public class MovieController {

    private final IMovieService movieService;

    @GetMapping("/now-showing")
    public ResponseEntity<ResponseWrapper<PagedResponse<Movie>>> getNowShowingMovies(
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(
                ResponseWrapper.<PagedResponse<Movie>>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(movieService.getNowShowingMovies(page))
                        .message("Now showing movies retrieved successfully")
                        .build()
        );
    }

    @GetMapping("/coming-soon")
    public ResponseEntity<ResponseWrapper<PagedResponse<Movie>>> getComingSoonMovies(
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(
                ResponseWrapper.<PagedResponse<Movie>>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(movieService.getComingSoonMovies(page))
                        .message("Coming soon movies retrieved successfully")
                        .build()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseWrapper<Movie>> getMovieById(@PathVariable Long id) {
        Movie movie = movieService.findById(id);
        return ResponseEntity.ok(
                ResponseWrapper.<Movie>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(movie)
                        .message("Movie with ID = " + id + " retrieved successfully")
                        .build()
        );
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResponseWrapper<MovieResponse>> createMovie(
            @Valid @ModelAttribute MovieRequestDTO movieRequestDTO) throws IOException {
        MovieResponse createdMovie = movieService.create(movieRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseWrapper.<MovieResponse>builder()
                        .status(HttpStatus.CREATED)
                        .code(HttpStatus.CREATED.value())
                        .data(createdMovie)
                        .message("Movie created successfully")
                        .build());
    }

    @PatchMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResponseWrapper<MovieResponse>> updateMovie(
            @PathVariable Long id,
            @ModelAttribute MoviePatchDTO dto) throws IOException {
        MovieResponse updated = movieService.update(id, dto);
        return ResponseEntity.ok(
                ResponseWrapper.<MovieResponse>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(updated)
                        .message("Movie with ID = " + id + " updated successfully")
                        .build()
        );
    }

    @GetMapping
    public ResponseEntity<ResponseWrapper<PagedResponse<MovieResponse>>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        return ResponseEntity.ok(
                ResponseWrapper.<PagedResponse<MovieResponse>>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(movieService.findAll(search, page, sortBy, direction))
                        .message("Movies retrieved successfully")
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseWrapper<Void>> delete(@PathVariable Long id) {
        movieService.delete(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseWrapper.<Void>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .message("Movie with ID = " + id + " deleted successfully")
                        .build());
    }
}
