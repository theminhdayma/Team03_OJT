package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.ResponseWrapper;
import com.ra.base_spring_boot.dto.req.BannerRequestDTO;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.model.Banner;
import com.ra.base_spring_boot.services.IBannerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/banners")
@RequiredArgsConstructor
public class BannerController {
    private final IBannerService bannerService;

    @GetMapping
    public ResponseEntity<ResponseWrapper<PagedResponse<Banner>>> getBanners(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String dir,
            @RequestParam(required = false) String position) {
        return ResponseEntity.ok().body(
                ResponseWrapper.<PagedResponse<Banner>>builder()
                        .code(200)
                        .status(HttpStatus.OK)
                        .data(bannerService.getBanners(page, sort, position, dir))
                        .message("List of banners")
                        .build()
        );
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResponseWrapper<Banner>> createBanner(
            @Valid @ModelAttribute BannerRequestDTO bannerRequestDTO
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ResponseWrapper.<Banner>builder()
                        .code(201)
                        .status(HttpStatus.CREATED)
                        .data(bannerService.createBanner(bannerRequestDTO))
                        .message("Banner created successfully")
                        .build()
        );
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseWrapper<Object>> deleteBanner(@PathVariable Long id) {
        bannerService.deleteBanner(id);
        return ResponseEntity.ok().body(
                ResponseWrapper.<Object>builder()
                        .code(200)
                        .status(HttpStatus.OK)
                        .message("Discount with ID = " + id + " deleted successfully")
                        .build()
        );
    }
}
