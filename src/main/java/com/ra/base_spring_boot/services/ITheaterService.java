package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.req.TheaterRequestDTO;
import com.ra.base_spring_boot.model.Theater;
import org.springframework.data.domain.Page;

import java.util.Optional;

public interface ITheaterService {
    Page<Theater> getTheaters(int page, String sort, String name, String dir);
    Optional<Theater> findTheaterById(Long theaterId);
    Theater createTheater(TheaterRequestDTO theaterRequestDTO);
    Theater updateTheater(TheaterRequestDTO theaterRequestDTO, Long theaterId);
    void deleteTheater(Long theaterId);
}
