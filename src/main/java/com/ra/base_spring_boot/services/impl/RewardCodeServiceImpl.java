package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.req.RewardCodeRequestDTO;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.dto.resp.Pagination;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.HttpNotFound;
import com.ra.base_spring_boot.model.RewardCode;
import com.ra.base_spring_boot.model.User;
import com.ra.base_spring_boot.repository.IRewardCodeRepository;
import com.ra.base_spring_boot.repository.IUserRepository;
import com.ra.base_spring_boot.security.principle.MyUserDetails;
import com.ra.base_spring_boot.services.IRewardCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RewardCodeServiceImpl implements IRewardCodeService {
    private final IRewardCodeRepository rewardCodeRepository;
    private final IUserRepository userRepository;

    @Override
    public PagedResponse<RewardCode> getRewardCodes(int page) {
        Pageable pageable = PageRequest.of(page - 1, 10);
        Page<RewardCode> rewardCodes = rewardCodeRepository.findAll(pageable);
        Pagination pagination = new Pagination();
        pagination.setPageSize(rewardCodes.getNumber() + 1);
        pagination.setTotalPages(rewardCodes.getTotalPages());
        pagination.setTotalItems(rewardCodes.getTotalElements());
        return new PagedResponse<>(rewardCodes.getContent(), pagination);
    }

    @Override
    public Optional<RewardCode> findRewardCodeById(Long id) {
        if (id == null || id <= 0) {
            throw new HttpBadRequest("Invalid ID");
        }
        return Optional.ofNullable(rewardCodeRepository.findById(id).orElseThrow(() -> new HttpNotFound("Reward code not found with id: " + id)));
    }

    @Override
    public RewardCode createRewardCode(RewardCodeRequestDTO requestDTO) {
        User user = userRepository.findById(requestDTO.getUserId())
                .orElseThrow(() -> new HttpNotFound("User not found"));
        String code = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        LocalDateTime expirationDate = LocalDateTime.parse(requestDTO.getExpirationDate(), DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        RewardCode rewardCode = RewardCode.builder()
                .code(code)
                .percentage(requestDTO.getPercentage())
                .user(user)
                .expirationDate(expirationDate)
                .createdAt(LocalDateTime.now())
                .isDeleted(false)
                .build();
        return rewardCodeRepository.save(rewardCode);
    }

    @Override
    public RewardCode updateRewardCode(RewardCodeRequestDTO requestDTO, Long id) {
        RewardCode existing = rewardCodeRepository.findById(id)
                .orElseThrow(() -> new HttpNotFound("Reward code not found"));
        User user = userRepository.findById(requestDTO.getUserId())
                .orElseThrow(() -> new HttpNotFound("User not found"));
        LocalDateTime expirationDate = LocalDateTime.parse(requestDTO.getExpirationDate(), DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        existing.setPercentage(requestDTO.getPercentage());
        existing.setUser(user);
        existing.setExpirationDate(expirationDate);
        existing.setUpdatedAt(LocalDateTime.now());
        return rewardCodeRepository.save(existing);
    }

    @Override
    public void deleteRewardCode(Long id) {
        RewardCode rewardCode = rewardCodeRepository.findById(id)
                .orElseThrow(() -> new HttpNotFound("Reward code not found"));
        rewardCode.setIsDeleted(true);
        rewardCode.setDeletedAt(LocalDateTime.now());
        rewardCodeRepository.save(rewardCode);
    }

    @Override
    public RewardCode redeemPoints(int pointsToRedeem) {
        if (pointsToRedeem <= 0) {
            throw new HttpBadRequest("Points to redeem must be positive");
        }
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = null;
        if (principal instanceof MyUserDetails) {
            user = ((MyUserDetails) principal).getUser();
        } else if (principal instanceof String) {
            user = userRepository.findByEmail((String) principal);
        }
        if (user == null) {
            throw new HttpBadRequest("You must be logged in to redeem points");
        }
        if (user.getPoints() < pointsToRedeem) {
            throw new HttpBadRequest("Not enough points");
        }
        // Assume 1 point = 5% discount for simplicity
        double percentage = pointsToRedeem * 5;
        if (percentage > 100) {
            throw new HttpBadRequest("Percentage cannot exceed 100%");
        }
        String code = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        RewardCode rewardCode = RewardCode.builder()
                .code(code)
                .percentage(percentage)
                .user(user)
                .used(false)
                .expirationDate(LocalDateTime.now().plusMonths(1))
                .createdAt(LocalDateTime.now())
                .isDeleted(false)
                .build();
        user.setPoints(user.getPoints() - pointsToRedeem);
        userRepository.save(user);
        return rewardCodeRepository.save(rewardCode);
    }
}