package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.ResponseWrapper;
import com.ra.base_spring_boot.dto.req.GenreRequestDTO;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.model.Genre;
import com.ra.base_spring_boot.services.IGenreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/genres")
@RequiredArgsConstructor
public class GenreController {

    private final IGenreService genreService;

    @GetMapping
    public ResponseEntity<ResponseWrapper<PagedResponse<Genre>>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        PagedResponse<Genre> result = genreService.findAll(page, name, sortBy, direction);
        ResponseWrapper<PagedResponse<Genre>> wrapper = ResponseWrapper.<PagedResponse<Genre>>builder()
                .status(HttpStatus.OK)
                .code(HttpStatus.OK.value())
                .data(result)
                .message("Genres retrieved successfully")
                .build();

        return ResponseEntity.ok(wrapper);
    }

    @PostMapping
    public ResponseEntity<ResponseWrapper<Genre>> save(@Valid @RequestBody GenreRequestDTO dto) {
        Genre genre = genreService.save(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseWrapper.<Genre>builder()
                        .status(HttpStatus.CREATED)
                        .code(HttpStatus.CREATED.value())
                        .data(genre)
                        .message("Genre created successfully")
                        .build()
                );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseWrapper<Genre>> update(@PathVariable Long id, @Valid @RequestBody GenreRequestDTO dto) {
        Genre genre = genreService.update(id, dto);
        return ResponseEntity.ok(
                ResponseWrapper.<Genre>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(genre)
                        .message("Genre updated successfully")
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseWrapper<Void>> delete(@PathVariable Long id) {
        genreService.delete(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseWrapper.<Void>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .message("Genre deleted successfully")
                        .build()
                );
    }

}
