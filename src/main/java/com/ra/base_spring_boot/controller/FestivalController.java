package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.ResponseWrapper;
import com.ra.base_spring_boot.dto.req.FestivalRequestDTO;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.model.Festival;
import com.ra.base_spring_boot.services.IFestivalService;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/festivals")
@RequiredArgsConstructor
public class FestivalController {

    private final IFestivalService festivalService;

    @GetMapping
    public ResponseEntity<ResponseWrapper<PagedResponse<Festival>>> getCurrentFestivals(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "2") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(
                ResponseWrapper.<PagedResponse<Festival>>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(festivalService.getCurrentFestivals(pageable))
                        .message("List of current festivals")
                        .build()
        );
    }

    @GetMapping("/search")
    public ResponseEntity<ResponseWrapper<PagedResponse<Festival>>> searchFestivals(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "2") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(
                ResponseWrapper.<PagedResponse<Festival>>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(festivalService.searchFestivals(keyword, pageable))
                        .message("Search results for festivals with keyword: " + keyword)
                        .build()
        );
    }

    @GetMapping("/{festivalId}")
    public ResponseEntity<ResponseWrapper<Festival>> getFestivalDetails(
            @Parameter(description = "Festival ID", example = "1") @PathVariable Long festivalId) {
        return ResponseEntity.ok(
                ResponseWrapper.<Festival>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(festivalService.getFestivalDetails(festivalId))
                        .message("Details of festival with ID: " + festivalId)
                        .build()
        );
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResponseWrapper<Festival>> createFestival(
            @Valid @ModelAttribute FestivalRequestDTO festivalRequestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ResponseWrapper.<Festival>builder()
                        .status(HttpStatus.CREATED)
                        .code(HttpStatus.CREATED.value())
                        .data(festivalService.createFestival(festivalRequestDTO))
                        .message("Festival created successfully")
                        .build()
        );
    }

    @PutMapping(path = "/{festivalId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResponseWrapper<Festival>> updateFestival(
            @Parameter(description = "Festival ID", example = "1") @PathVariable Long festivalId,
            @Valid @ModelAttribute FestivalRequestDTO festivalRequestDTO) {
        return ResponseEntity.ok(
                ResponseWrapper.<Festival>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(festivalService.updateFestival(festivalId, festivalRequestDTO))
                        .message("Festival updated successfully")
                        .build()
        );
    }

    @DeleteMapping("/{festivalId}")
    public ResponseEntity<ResponseWrapper<String>> softDeleteFestival(
            @Parameter(description = "Festival ID", example = "1") @PathVariable Long festivalId) {
        festivalService.softDeleteFestival(festivalId);
        return ResponseEntity.ok(ResponseWrapper.<String>builder()
                .status(HttpStatus.OK)
                .code(HttpStatus.OK.value())
                .message("Festival soft erased successfully")
                .build());
    }
}