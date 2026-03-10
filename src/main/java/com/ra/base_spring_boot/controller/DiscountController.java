package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.ResponseWrapper;
import com.ra.base_spring_boot.dto.req.DiscountRequestDTO;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.model.Discount;
import com.ra.base_spring_boot.services.IDiscountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/discounts")
@RequiredArgsConstructor
public class DiscountController {
    private final IDiscountService discountService;

    @GetMapping
    public ResponseEntity<ResponseWrapper<PagedResponse<Discount>>> getDiscounts(
            @RequestParam(defaultValue = "1") int page) {
        return ResponseEntity.ok().body(
                ResponseWrapper.<PagedResponse<Discount>>builder()
                        .code(200)
                        .status(HttpStatus.OK)
                        .data(discountService.getDiscounts(page))
                        .message("Discounts retrieved successfully")
                        .build()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseWrapper<Discount>> getDiscountById(@PathVariable Long id) {
        return ResponseEntity.ok().body(
                ResponseWrapper.<Discount>builder()
                        .code(200)
                        .status(HttpStatus.OK)
                        .data(discountService.findDiscountById(id).orElseThrow(() -> new RuntimeException("No discount available with ID = " + id)))
                        .build()
        );
    }

    @PostMapping
    public ResponseEntity<ResponseWrapper<Discount>> createDiscount(@Valid @RequestBody DiscountRequestDTO discountRequestDTO) {
        return ResponseEntity.status(201).body(
                ResponseWrapper.<Discount>builder()
                        .code(201)
                        .status(HttpStatus.CREATED)
                        .data(discountService.createDiscount(discountRequestDTO))
                        .message("Discount created successfully")
                        .build()
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseWrapper<Discount>> updateDiscount(@PathVariable Long id, @RequestBody DiscountRequestDTO discountRequestDTO) {
        return ResponseEntity.ok().body(
                ResponseWrapper.<Discount>builder()
                        .code(200)
                        .status(HttpStatus.OK)
                        .data(discountService.updateDiscount(discountRequestDTO, id))
                        .message("Discount updated successfully")
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseWrapper<Void>> deleteDiscount(@PathVariable Long id) {
        discountService.deleteDiscount(id);
        return ResponseEntity.ok().body(
                ResponseWrapper.<Void>builder()
                        .code(200)
                        .status(HttpStatus.OK)
                        .message("Discount deleted successfully")
                        .build()
        );
    }
}
