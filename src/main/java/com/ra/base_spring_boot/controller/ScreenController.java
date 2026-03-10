package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.ResponseWrapper;
import com.ra.base_spring_boot.dto.req.ScreenCreateRequest;
import com.ra.base_spring_boot.dto.req.ScreenUpdateRequest;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.dto.resp.ScreenResponse;
import com.ra.base_spring_boot.services.IScreenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/screens")
@RequiredArgsConstructor
public class ScreenController {

    private final IScreenService screenService;

    @GetMapping
    public ResponseEntity<ResponseWrapper<PagedResponse<ScreenResponse>>> getAllScreens(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String[] sort) {

        Sort.Direction direction = Sort.Direction.fromString(sort[1]);
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));

        PagedResponse<ScreenResponse> pagedResponse = screenService.findAllPaged(keyword, pageable);

        return ResponseEntity.ok(ResponseWrapper.<PagedResponse<ScreenResponse>>builder()
                .status(HttpStatus.OK)
                .code(HttpStatus.OK.value())
                .data(pagedResponse)
                .message("Get all screens successfully")
                .build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseWrapper<ScreenResponse>> getScreenById(@PathVariable Long id) {
        ScreenResponse screen = screenService.findById(id);
        return ResponseEntity.ok(ResponseWrapper.<ScreenResponse>builder()
                .status(HttpStatus.OK)
                .code(HttpStatus.OK.value())
                .data(screen)
                .message("Get screen by id successfully")
                .build());
    }

    @PostMapping
    public ResponseEntity<ResponseWrapper<ScreenResponse>> createScreen(@Valid @RequestBody ScreenCreateRequest screenRequest) {
        ScreenResponse createdScreen = screenService.create(screenRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(ResponseWrapper.<ScreenResponse>builder()
                .status(HttpStatus.CREATED)
                .code(HttpStatus.CREATED.value())
                .data(createdScreen)
                .message("Screen created successfully")
                .build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseWrapper<ScreenResponse>> updateScreen(@PathVariable Long id, @Valid @RequestBody ScreenUpdateRequest screenRequest) {
        ScreenResponse updatedScreen = screenService.update(id, screenRequest);
        return ResponseEntity.ok(ResponseWrapper.<ScreenResponse>builder()
                .status(HttpStatus.OK)
                .code(HttpStatus.OK.value())
                .data(updatedScreen)
                .message("Screen updated successfully")
                .build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseWrapper<String>> deleteScreen(@PathVariable Long id) {
        screenService.softDelete(id);
        return ResponseEntity.ok(ResponseWrapper.<String>builder()
                .status(HttpStatus.OK)
                .code(HttpStatus.OK.value())
                .message("Screen soft erased successfully")
                .build());
    }
}