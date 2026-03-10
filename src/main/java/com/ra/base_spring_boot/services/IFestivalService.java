package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.req.FestivalRequestDTO;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.model.Festival;
import org.springframework.data.domain.Pageable;

public interface IFestivalService {
    PagedResponse<Festival> getCurrentFestivals(Pageable pageable);
    PagedResponse<Festival> searchFestivals(String keyword, Pageable pageable);
    Festival getFestivalDetails(Long festivalId);
    Festival createFestival(FestivalRequestDTO festivalRequestDTO);
    Festival updateFestival(Long festivalId, FestivalRequestDTO festivalRequestDTO);
    void softDeleteFestival(Long festivalId);
}