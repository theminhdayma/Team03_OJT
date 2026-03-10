package com.ra.base_spring_boot.services;


import com.ra.base_spring_boot.dto.req.ScreenCreateRequest;
import com.ra.base_spring_boot.dto.req.ScreenUpdateRequest;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.dto.resp.ScreenResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IScreenService {
    PagedResponse<ScreenResponse> findAllPaged(String keyword, Pageable pageable);
    Page<ScreenResponse> findAll(String keyword, Pageable pageable);
    ScreenResponse findById(Long id);
    ScreenResponse create(ScreenCreateRequest screenRequest);
    ScreenResponse update(Long id, ScreenUpdateRequest screenRequest);
    void softDelete(Long id);
}