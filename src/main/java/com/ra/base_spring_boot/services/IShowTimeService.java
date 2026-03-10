package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.req.ShowTimeDto;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.model.ShowTime;
import org.springframework.data.domain.Pageable;

import java.util.List;


public interface IShowTimeService {
    ShowTime addShowTime(ShowTimeDto dto);
    PagedResponse<ShowTime> getAllShowTimes(Pageable pageable);
    List<ShowTime> getShowTimesToEndOfWeek();
}