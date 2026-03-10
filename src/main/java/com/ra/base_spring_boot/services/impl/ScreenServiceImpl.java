package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.req.ScreenCreateRequest;
import com.ra.base_spring_boot.dto.req.ScreenUpdateRequest;
import com.ra.base_spring_boot.dto.req.SeatCreateRequest;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.dto.resp.Pagination;
import com.ra.base_spring_boot.dto.resp.ScreenResponse;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.HttpConflict;
import com.ra.base_spring_boot.exception.HttpNotFound;
import com.ra.base_spring_boot.model.Screen;
import com.ra.base_spring_boot.model.Theater;
import com.ra.base_spring_boot.model.constants.SeatType;
import com.ra.base_spring_boot.repository.IScreenRepository;
import com.ra.base_spring_boot.repository.IShowTimeRepository;
import com.ra.base_spring_boot.repository.ITheaterRepository;
import com.ra.base_spring_boot.services.IScreenService;
import com.ra.base_spring_boot.services.ISeatService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ScreenServiceImpl implements IScreenService {

    private final IScreenRepository screenRepository;
    private final ITheaterRepository theaterRepository;
    private final ISeatService seatService;
    private final IShowTimeRepository showTimeRepository;

    @Override
    public PagedResponse<ScreenResponse> findAllPaged(String keyword, Pageable pageable) {
        Page<ScreenResponse> screens = findAll(keyword, pageable);
        return new PagedResponse<>(
                screens.getContent(),
                new Pagination(
                        screens.getNumber(),
                        screens.getSize(),
                        screens.getTotalPages(),
                        screens.getTotalElements()
                )
        );
    }

    @Override
    public Page<ScreenResponse> findAll(String keyword, Pageable pageable) {
        Specification<Screen> spec = Specification.where((root, query, cb) ->
                cb.and(
                        cb.equal(root.get("isDeleted"), false),
                        cb.equal(root.get("theater").get("isDeleted"), false)
                ));

        if (keyword != null && !keyword.isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.like(root.get("name"), "%" + keyword + "%"));
        }

        Page<Screen> screens = screenRepository.findAll(spec, pageable);
        return screens.map(this::convertToResponse);
    }

    @Override
    public ScreenResponse findById(Long id) {
        Screen screen = screenRepository.findById(id)
                .orElseThrow(() -> new HttpNotFound("Screen with id not found: " + id));
        return convertToResponse(screen);
    }

    @Override
    public ScreenResponse create(ScreenCreateRequest screenRequest) {
        if (screenRequest.getSeatingCapacity() <= 0) {
            throw new HttpBadRequest("Seat capacity must be greater than 0");
        }
        Theater theater = theaterRepository.findById(screenRequest.getTheaterId())
                .orElseThrow(() -> new HttpNotFound("Movie theater with id: " + screenRequest.getTheaterId() + " does not exist or has been soft deleted"));

        screenRepository.findByNameAndTheaterId(screenRequest.getName(), screenRequest.getTheaterId())
                .ifPresent(screen -> {
                    throw new HttpConflict("Screening room name '" + screenRequest.getName() + "' existed in this cinema");
                });

        // Parse seatLayout
        String[] parts = screenRequest.getSeatLayout().split("x");
        if (parts.length != 2) {
            throw new HttpBadRequest("Invalid seat layout format. Must be in 'axb' format.");
        }
        int rows;
        int cols;
        try {
            rows = Integer.parseInt(parts[0]);
            cols = Integer.parseInt(parts[1]);
            if (rows <= 0 || cols <= 0) {
                throw new HttpBadRequest("Rows and columns must be positive integers.");
            }
            if (screenRequest.getSeatingCapacity() > rows * cols) {
                throw new HttpBadRequest("Seating capacity must not exceed rows x columns.");
            }
        } catch (NumberFormatException e) {
            throw new HttpBadRequest("Invalid numbers in seat layout.");
        }

        Screen screen = Screen.builder()
                .name(screenRequest.getName())
                .seatingCapacity(screenRequest.getSeatingCapacity())
                .theater(theater)
                .createdAt(LocalDateTime.now())
                .isDeleted(false)
                .build();

        screen = screenRepository.save(screen);

        int createdSeats = 0;
        for (int r = 0; r < rows && createdSeats < screenRequest.getSeatingCapacity(); r++) {
            char rowChar = (char) ('A' + r);
            for (int c = 1; c <= cols && createdSeats < screenRequest.getSeatingCapacity(); c++) {
                String seatNum = rowChar + String.valueOf(c);
                SeatCreateRequest seatReq = SeatCreateRequest.builder()
                        .seatNumber(seatNum)
                        .seatType(SeatType.STANDARD)
                        .screenId(screen.getId())
                        .build();
                seatService.create(seatReq);
                createdSeats++;
            }
        }

        return convertToResponse(screen);
    }


    @Override
    public ScreenResponse update(Long id, ScreenUpdateRequest screenRequest) {

        Screen screen = screenRepository.findById(id)
                .orElseThrow(() -> new HttpNotFound("Screen with id not found: " + id));

        if (screen.getIsDeleted()) {
            throw new HttpBadRequest("Cannot update deleted Screen");
        }

        screenRepository.findByNameAndTheaterId(screenRequest.getName(), screen.getTheater().getId())
                .ifPresent(existingScreen -> {
                    if (!existingScreen.getId().equals(id)) {
                        throw new HttpConflict("Screening room name '" + screenRequest.getName() + "' existed in this cinema");
                    }
                });

        screen.setName(screenRequest.getName());
        screen.setUpdatedAt(LocalDateTime.now());

        screen = screenRepository.save(screen);
        return convertToResponse(screen);
    }

    @Override
    public void softDelete(Long id) {
        Screen screen = screenRepository.findById(id)
                .orElseThrow(() -> new HttpNotFound("Screen with id not found: " + id));

        // Check for ongoing or upcoming showtimes
        if (showTimeRepository.existsByScreen_IdAndIsDeletedFalseAndEndTimeAfter(id, LocalDateTime.now())) {
            throw new HttpBadRequest("Cannot delete screen as it has ongoing or upcoming showtimes");
        }

        screen.setIsDeleted(true);
        screen.setDeletedAt(LocalDateTime.now());
        screenRepository.save(screen);
    }

    private ScreenResponse convertToResponse(Screen screen) {
        return ScreenResponse.builder()
                .id(screen.getId())
                .name(screen.getName())
                .seatingCapacity(screen.getSeatingCapacity())
                .theaterId(screen.getTheater().getId())
                .createdAt(screen.getCreatedAt())
                .updatedAt(screen.getUpdatedAt())
                .build();
    }
}
