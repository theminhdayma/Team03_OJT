package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.req.DiscountRequestDTO;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.model.Discount;

import java.util.List;
import java.util.Optional;
public interface IDiscountService {
    PagedResponse<Discount> getDiscounts(int page);
    Optional<Discount> findDiscountById(Long discountId);
    Discount createDiscount(DiscountRequestDTO discountRequestDTO);
    Discount updateDiscount(DiscountRequestDTO discountRequestDTO, Long discountId);
    void deleteDiscount(Long discountId);
}
