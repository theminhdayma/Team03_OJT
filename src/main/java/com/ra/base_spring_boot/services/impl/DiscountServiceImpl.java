package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.dto.resp.Pagination;
import com.ra.base_spring_boot.exception.HttpNotFound;
import com.ra.base_spring_boot.model.Banner;
import com.ra.base_spring_boot.services.IDiscountService;
import com.ra.base_spring_boot.dto.req.DiscountRequestDTO;
import com.ra.base_spring_boot.model.Discount;
import com.ra.base_spring_boot.repository.IDiscountRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class DiscountServiceImpl implements IDiscountService {
    private final IDiscountRepository discountRepository;

    @Override
    public PagedResponse<Discount> getDiscounts(int page) {
        Pageable pageable = PageRequest.of(page - 1, 2);

        Page<Discount> discountPage = discountRepository.findAllActive(pageable);

        Pagination pagination = new Pagination(
                discountPage.getNumber() + 1,
                discountPage.getSize(),
                discountPage.getTotalPages(),
                discountPage.getTotalElements()
        );

        return new PagedResponse<>(discountPage.getContent(), pagination);
    }

    @Override
    public Optional<Discount> findDiscountById(Long discountId) {
        return discountRepository.findById(discountId);
    }

    @Override
    public Discount createDiscount(DiscountRequestDTO discountRequestDTO) {
        Discount discount = Discount.builder()
                .title(discountRequestDTO.getTitle())
                .code(discountRequestDTO.getCode())
                .percentage(discountRequestDTO.getPercentage())
                .startTime(discountRequestDTO.getStartTime() != null ? discountRequestDTO.getStartTime() : LocalDateTime.now())
                .endTime(discountRequestDTO.getEndTime())
                .isDeleted(false)
                .bookings(null)
                .build();
        return discountRepository.save(discount);
    }

    @Override
    public Discount updateDiscount(DiscountRequestDTO discountRequestDTO, Long discountId) {
        Discount discount = discountRepository.findById(discountId).orElseThrow(()-> new HttpNotFound("discount not found"));

        discount.setTitle(discountRequestDTO.getTitle());
        discount.setCode(discountRequestDTO.getCode());
        discount.setPercentage(discountRequestDTO.getPercentage());
        discount.setStartTime(discountRequestDTO.getStartTime());
        discount.setEndTime(discountRequestDTO.getEndTime());

        return discountRepository.save(discount);
    }

    @Override
    public void deleteDiscount(Long discountId) {
        Discount discount = discountRepository.findById(discountId).orElseThrow(() -> new RuntimeException("No discount available with ID = " + discountId));

        discount.setIsDeleted(true);
        discount.setDeletedAt(LocalDateTime.now());
        discountRepository.save(discount);
    }
}
