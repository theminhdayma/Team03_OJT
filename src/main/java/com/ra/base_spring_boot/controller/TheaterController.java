package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.ResponseWrapper;
import com.ra.base_spring_boot.dto.req.TheaterRequestDTO;
import com.ra.base_spring_boot.services.ITheaterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/theaters")
@RequiredArgsConstructor
public class TheaterController {
    private final ITheaterService theaterService;

    @GetMapping
    public ResponseEntity<?> getTheaters(@Valid
                                         @RequestParam(defaultValue = "1") int page,
                                         @RequestParam(defaultValue = "id") String sort,
                                         @RequestParam(defaultValue = "asc") String dir,
                                         @RequestParam(required = false) String name) {
        return ResponseEntity.ok().body(
                ResponseWrapper.builder()
                        .code(200)
                        .status(HttpStatus.OK)
                        .data(theaterService.getTheaters(page, sort, name, dir))
                        .message("List of theaters")
                        .build()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTheaterById(@PathVariable Long id) {
        return ResponseEntity.ok().body(
                ResponseWrapper.builder()
                        .code(200)
                        .status(HttpStatus.OK)
                        .data(theaterService.findTheaterById(id))
                        .message("Get theater by id: " + id)
                        .build()
        );
    }

    @PostMapping
    public ResponseEntity<?> createTheater(@Valid @RequestBody TheaterRequestDTO theaterRequestDTO) {
        return ResponseEntity.status(201).body(
                ResponseWrapper.builder()
                        .code(201)
                        .status(HttpStatus.CREATED)
                        .data(theaterService.createTheater(theaterRequestDTO))
                        .message("Create new theater successfully")
                        .build()
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTheater(@PathVariable Long id, @RequestBody TheaterRequestDTO theaterRequestDTO) {
        return ResponseEntity.ok().body(
                ResponseWrapper.builder()
                        .code(200)
                        .status(HttpStatus.OK)
                        .data(theaterService.updateTheater(theaterRequestDTO, id))
                        .message("Update theater successfully")
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTheater(@PathVariable Long id) {
        theaterService.deleteTheater(id);
        return ResponseEntity.ok().body(
                ResponseWrapper.builder()
                        .code(200)
                        .status(HttpStatus.OK)
                        .data(null)
                        .message("Delete theater successfully")
                        .build()
        );
    }
}
