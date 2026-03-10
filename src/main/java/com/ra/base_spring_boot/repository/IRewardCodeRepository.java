package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.RewardCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IRewardCodeRepository extends JpaRepository<RewardCode, Long> {
    RewardCode findByCodeAndIsDeletedFalse(String rewardCode);
}