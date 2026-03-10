package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.ResponseWrapper;
import com.ra.base_spring_boot.dto.req.RewardCodeRequestDTO;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.model.RewardCode;
import com.ra.base_spring_boot.services.IRewardCodeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/rewards")
@RequiredArgsConstructor
public class RewardController {
    private final IRewardCodeService rewardCodeService;

    @GetMapping
    public ResponseEntity<ResponseWrapper<PagedResponse<RewardCode>>> getRewardCodes(
            @RequestParam(defaultValue = "1") int page) {
        return ResponseEntity.ok().body(
                ResponseWrapper.<PagedResponse<RewardCode>>builder()
                        .code(200)
                        .status(HttpStatus.OK)
                        .data(rewardCodeService.getRewardCodes(page))
                        .build()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseWrapper<RewardCode>> getRewardCodeById(@PathVariable Long id) {
        return ResponseEntity.ok().body(
                ResponseWrapper.<RewardCode>builder()
                        .code(200)
                        .status(HttpStatus.OK)
                        .data(rewardCodeService.findRewardCodeById(id).orElseThrow(() -> new RuntimeException("No reward code available with ID = " + id)))
                        .build()
        );
    }

    @PostMapping
    public ResponseEntity<ResponseWrapper<RewardCode>> createRewardCode(@Valid @RequestBody RewardCodeRequestDTO requestDTO) {
        return ResponseEntity.status(201).body(
                ResponseWrapper.<RewardCode>builder()
                        .code(201)
                        .status(HttpStatus.CREATED)
                        .data(rewardCodeService.createRewardCode(requestDTO))
                        .build()
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseWrapper<RewardCode>> updateRewardCode(@PathVariable Long id, @Valid @RequestBody RewardCodeRequestDTO requestDTO) {
        return ResponseEntity.ok().body(
                ResponseWrapper.<RewardCode>builder()
                        .code(200)
                        .status(HttpStatus.OK)
                        .data(rewardCodeService.updateRewardCode(requestDTO, id))
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseWrapper<String>> deleteRewardCode(@PathVariable Long id) {
        rewardCodeService.deleteRewardCode(id);
        return ResponseEntity.ok(ResponseWrapper.<String>builder()
                .status(HttpStatus.OK)
                .code(HttpStatus.OK.value())
                .data("Reward code soft erased successfully")
                .build());
    }

    @PostMapping("/redeem")
    public ResponseEntity<ResponseWrapper<RewardCode>> redeemPoints(@RequestParam int points) {
        return ResponseEntity.status(201).body(
                ResponseWrapper.<RewardCode>builder()
                        .code(201)
                        .status(HttpStatus.CREATED)
                        .data(rewardCodeService.redeemPoints(points))
                        .build()
        );
    }
}