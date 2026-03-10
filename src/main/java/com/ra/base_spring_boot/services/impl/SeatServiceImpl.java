package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.model.constants.StatusSeat;
import com.ra.base_spring_boot.dto.resp.Pagination;
import com.ra.base_spring_boot.repository.ISeatRepository;
import com.ra.base_spring_boot.services.ISeatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import com.ra.base_spring_boot.dto.req.SeatCreateRequest;
import com.ra.base_spring_boot.dto.req.SeatUpdateRequest;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.dto.resp.SeatResponse;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.HttpConflict;
import com.ra.base_spring_boot.exception.HttpNotFound;
import com.ra.base_spring_boot.model.Screen;
import com.ra.base_spring_boot.model.Seat;
import com.ra.base_spring_boot.repository.IScreenRepository;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SeatServiceImpl implements ISeatService {
    private final ISeatRepository seatRepository;
    private final IScreenRepository screenRepository;

    @Override
    public Page<Seat> findAllPaged(String keyword, int page, String dir, String sort) {
        Sort.Direction direction = dir.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(page - 1, 2, Sort.by(direction, sort));

        if (keyword != null && !keyword.trim().isEmpty()) {
            if (!seatRepository.existsBySeatNumberContainingIgnoreCase(keyword)) {
                throw new RuntimeException("Seat number is not available");
            }
            return seatRepository.findBySeatNumberContainingIgnoreCaseAndIsDeletedFalse(keyword, pageable);
        }
        return seatRepository.findAll(pageable);
    }


    @Override
    public PagedResponse<SeatResponse> findAllPaged(int keyword, String page, String dir, String sort) {
        return null;
    }

    @Override
    public Page<SeatResponse> findAll(String keyword, Pageable pageable) {
        Specification<Seat> spec = Specification.where((root, query, cb) ->
                cb.and(
                        cb.equal(root.get("isDeleted"), false),
                        cb.equal(root.get("screen").get("isDeleted"), false)
                ));

        if (keyword != null && !keyword.isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.like(root.get("seatNumber"), "%" + keyword + "%"));
        }

        Page<Seat> seats = seatRepository.findAll(spec, pageable);
        return seats.map(this::convertToResponse);
    }

    @Override
    public SeatResponse findById(Long id) {
        Seat seat = seatRepository.findById(id)
                .orElseThrow(() -> new HttpNotFound("Seat with id not found: " + id));
        return convertToResponse(seat);
    }

    @Override
    public SeatResponse create(SeatCreateRequest seatRequest) {
        Screen screen = screenRepository.findById(seatRequest.getScreenId())
                .orElseThrow(() -> new HttpNotFound("Screen with id: " + seatRequest.getScreenId() + " does not exist or has been soft deleted"));

        seatRepository.findBySeatNumberAndScreenId(seatRequest.getSeatNumber(), seatRequest.getScreenId())
                .ifPresent(seat -> {
                    throw new HttpConflict("Seat number '" + seatRequest.getSeatNumber() + "' already exists in this screen");
                });

        Seat seat = Seat.builder()
                .seatNumber(seatRequest.getSeatNumber())
                .seatType(seatRequest.getSeatType())
                .screen(screen)
                .createdAt(LocalDateTime.now())
                .isDeleted(false)
                .build();

        seat = seatRepository.save(seat);
        return convertToResponse(seat);
    }

    @Override
    public SeatResponse update(Long id, SeatUpdateRequest seatRequest) {
        Seat seat = seatRepository.findById(id)
                .orElseThrow(() -> new HttpNotFound("Seat with id not found: " + id));

        if (seat.getIsDeleted()) {
            throw new HttpBadRequest("Cannot update deleted Seat");
        }

        seatRepository.findBySeatNumberAndScreenId(seatRequest.getSeatNumber(), seat.getScreen().getId())
                .ifPresent(existingSeat -> {
                    if (!existingSeat.getId().equals(id)) {
                        throw new HttpConflict("Seat number '" + seatRequest.getSeatNumber() + "' already exists in this screen");
                    }
                });

        seat.setSeatNumber(seatRequest.getSeatNumber());
        seat.setSeatType(seatRequest.getSeatType());
        seat.setUpdatedAt(LocalDateTime.now());

        seat = seatRepository.save(seat);
        return convertToResponse(seat);
    }

    @Override
    public void softDelete(Long id) {
        Seat seat = seatRepository.findById(id)
                .orElseThrow(() -> new HttpNotFound("Seat with id not found: " + id));
        seat.setIsDeleted(true);
        seat.setDeletedAt(LocalDateTime.now());
        seatRepository.save(seat);
    }

    @Override
    public PagedResponse<SeatResponse> findByScreenId(Long screenId, Pageable pageable) {
        screenRepository.findById(screenId)
                .orElseThrow(() -> new HttpNotFound("Screen with id: " + screenId + " does not exist or has been soft deleted"));

        Page<Seat> seats = seatRepository.findByScreen_IdAndIsDeletedFalse(screenId, pageable);

        List<SeatResponse> seatResponses = seats.stream()
                .map(this::convertToResponse)
                .toList();

        Pagination pagination = new Pagination(
                seats.getNumber() + 1,
                seats.getSize(),
                seats.getTotalPages(),
                seats.getTotalElements()
        );

        return new PagedResponse<>(seatResponses, pagination);
    }


    private SeatResponse convertToResponse(Seat seat) {
        return SeatResponse.builder()
                .id(seat.getId())
                .seatNumber(seat.getSeatNumber())
                .seatType(seat.getSeatType())
                .screenId(seat.getScreen().getId())
                .createdAt(seat.getCreatedAt())
                .updatedAt(seat.getUpdatedAt())
                .build();
    }


}
