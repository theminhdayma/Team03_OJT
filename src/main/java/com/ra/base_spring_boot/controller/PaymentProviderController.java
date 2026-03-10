package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.ResponseWrapper;
import com.ra.base_spring_boot.dto.req.PaymentProviderRequestDTO;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.model.PaymentProvider;
import com.ra.base_spring_boot.services.IPaymentProviderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payment-providers")
@RequiredArgsConstructor
public class PaymentProviderController {

    private final IPaymentProviderService paymentProviderService;

    @GetMapping
    public ResponseEntity<ResponseWrapper<PagedResponse<PaymentProvider>>> getAllPaymentProviders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                ResponseWrapper.<PagedResponse<PaymentProvider>>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(paymentProviderService.getAllPaymentProviders(page, size))
                        .message("Payment providers retrieved successfully")
                        .build()
        );
    }

    @PostMapping
    public ResponseEntity<ResponseWrapper<PaymentProvider>> createPaymentProvider(
            @Valid @RequestBody PaymentProviderRequestDTO requestDTO) {
        PaymentProvider createdProvider = paymentProviderService.createPaymentProvider(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ResponseWrapper.<PaymentProvider>builder()
                        .status(HttpStatus.CREATED)
                        .code(HttpStatus.CREATED.value())
                        .data(createdProvider)
                        .message("Payment provider created successfully")
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseWrapper<String>> deletePaymentProvider(@PathVariable Long id) {
        paymentProviderService.deletePaymentProvider(id);
        return ResponseEntity.ok(
                ResponseWrapper.<String>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .message("The payment provider has been successfully deleted.")
                        .build()
        );
    }
}
