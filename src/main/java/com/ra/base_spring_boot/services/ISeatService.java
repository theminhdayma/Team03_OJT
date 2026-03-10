package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.req.SeatCreateRequest;
import com.ra.base_spring_boot.dto.req.SeatUpdateRequest;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.dto.resp.SeatResponse;
import com.ra.base_spring_boot.model.Seat;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ISeatService {
    Page<Seat> findAllPaged(@Valid String keyword, int page, String dir, String sort);

    PagedResponse<SeatResponse> findAllPaged(@Valid int keyword, String page, String dir, String sort);
    Page<SeatResponse> findAll(String keyword, Pageable pageable);
    SeatResponse findById(Long id);
    SeatResponse create(SeatCreateRequest seatRequest);
    SeatResponse update(Long id, SeatUpdateRequest seatRequest);
    void softDelete(Long id);
    PagedResponse<SeatResponse> findByScreenId(Long screenId, Pageable pageable);
}
