package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.req.TheaterRequestDTO;
import com.ra.base_spring_boot.exception.HttpNotFound;
import com.ra.base_spring_boot.model.Theater;
import com.ra.base_spring_boot.repository.ITheaterRepository;
import com.ra.base_spring_boot.services.ITheaterService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class TheaterServiceImpl implements ITheaterService {
    private final ITheaterRepository theaterRepository;
    
    @Override
    public Page<Theater> getTheaters(int page, String sort, String name,  String dir) {
        Pageable pageable = PageRequest.of(page - 1, 5,
                Sort.by(dir.equals("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, sort));
        if (name != null && !name.trim().isEmpty()) {
            if (!theaterRepository.existsByNameContainingIgnoreCase(name)) {
                throw new HttpNotFound("Name theater is not available");
            }
            return theaterRepository.findByNameContainingIgnoreCaseAndIsDeletedFalse(name, pageable);
        }

        return theaterRepository.findAllActive(pageable);
    }


    @Override
    public Optional<Theater> findTheaterById(Long theaterId) {
        if (!theaterRepository.existsById(theaterId)) {
            throw new HttpNotFound("No theater available with ID = " + theaterId);
        }
        return theaterRepository.findById(theaterId);
    }

    @Override
    public Theater createTheater(TheaterRequestDTO theaterRequestDTO) {
        Theater theater = Theater.builder()
                .name(theaterRequestDTO.getName())
                .location(theaterRequestDTO.getLocation())
                .phone(theaterRequestDTO.getPhone())
                .createdAt(LocalDateTime.now())
                .updatedAt(null)
                .isDeleted(false)
                .screens(new ArrayList<>())
                .build();
        return theaterRepository.save(theater);
    }

    @Override
    public Theater updateTheater(TheaterRequestDTO theaterRequestDTO, Long theaterId) {
        Theater theater = theaterRepository.findById(theaterId).orElse(null);
        if (theater == null) {
            throw new HttpNotFound("No theater available with ID = " + theaterId);
        }

        theater.setName(theaterRequestDTO.getName());
        theater.setLocation(theaterRequestDTO.getLocation());
        theater.setPhone(theaterRequestDTO.getPhone());
        theater.setUpdatedAt(LocalDateTime.now());

        return theaterRepository.save(theater);
    }

    @Override
    public void deleteTheater(Long theaterId) {
        Theater theater = theaterRepository.findById(theaterId).orElse(null);
        if (theater == null) {
            throw new HttpNotFound("No theater available with ID = " + theaterId);
        }

        theater.setIsDeleted(true);
        theater.setDeletedAt(LocalDateTime.now());
        theaterRepository.save(theater);
    }
}
