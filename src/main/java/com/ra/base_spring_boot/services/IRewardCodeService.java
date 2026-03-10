package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.req.RewardCodeRequestDTO;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.model.RewardCode;

import java.util.Optional;

public interface IRewardCodeService {
    PagedResponse<RewardCode> getRewardCodes(int page);
    Optional<RewardCode> findRewardCodeById(Long id);
    RewardCode createRewardCode(RewardCodeRequestDTO requestDTO);
    RewardCode updateRewardCode(RewardCodeRequestDTO requestDTO, Long id);
    void deleteRewardCode(Long id);
    RewardCode redeemPoints(int pointsToRedeem);
}