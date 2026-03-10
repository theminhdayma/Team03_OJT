package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.req.TicketPriceCreateRequest;
import com.ra.base_spring_boot.dto.req.TicketPriceRequestDTO;
import com.ra.base_spring_boot.dto.req.TicketPriceUpdateRequest;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.dto.resp.Pagination;
import com.ra.base_spring_boot.dto.resp.TicketPriceResponse;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.HttpConflict;
import com.ra.base_spring_boot.exception.HttpNotFound;
import com.ra.base_spring_boot.model.TicketPrice;
import com.ra.base_spring_boot.model.constants.MovieType;
import com.ra.base_spring_boot.model.constants.SeatType;
import com.ra.base_spring_boot.repository.ITicketPriceRepository;
import com.ra.base_spring_boot.services.ITicketPriceService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TicketPriceServiceImpl implements ITicketPriceService {
    private static final Logger log = LoggerFactory.getLogger(TicketPriceServiceImpl.class);

    private final ITicketPriceRepository ticketPriceRepository;

    @Override
    public PagedResponse<TicketPrice> getTicketPrices(SeatType typeSeat, MovieType typeMovie, Pageable pageable) {
        Page<TicketPrice> ticketPricePage;
        if (typeSeat != null && typeMovie != null) {
            ticketPricePage = ticketPriceRepository.findByTypeSeatAndTypeMovie(typeSeat, typeMovie, pageable);
        } else {
            ticketPricePage = ticketPriceRepository.findAll(pageable);
        }
        return new PagedResponse<>(
                ticketPricePage.getContent(),
                new Pagination(
                        ticketPricePage.getNumber(),
                        ticketPricePage.getSize(),
                        ticketPricePage.getTotalPages(),
                        ticketPricePage.getTotalElements()
                )
        );
    }

    @Override
    public PagedResponse<TicketPriceResponse> findAllPaged(String keyword, Pageable pageable) {
        Page<TicketPriceResponse> ticketPrices = findAll(keyword, pageable);
        return new PagedResponse<>(
                ticketPrices.getContent(),
                new Pagination(
                        ticketPrices.getNumber(),
                        ticketPrices.getSize(),
                        ticketPrices.getTotalPages(),
                        ticketPrices.getTotalElements()
                )
        );
    }

    private Page<TicketPriceResponse> findAll(String keyword, Pageable pageable) {
        Specification<TicketPrice> spec = Specification.where((root, query, cb) ->
                cb.equal(root.get("isDeleted"), false));

        if (keyword != null && !keyword.isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(root.get("typeSeat").as(String.class), "%" + keyword + "%"),
                    cb.like(root.get("typeMovie").as(String.class), "%" + keyword + "%")
            ));
        }

        Page<TicketPrice> ticketPrices = ticketPriceRepository.findAll(spec, pageable);
        return ticketPrices.map(this::convertToResponse);
    }

    @Override
    public TicketPriceResponse findById(Long id) {
        TicketPrice ticketPrice = ticketPriceRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new HttpNotFound("Ticket price with id not found: " + id));
        return convertToResponse(ticketPrice);
    }

    @Override
    public TicketPriceResponse create(TicketPriceCreateRequest ticketPriceRequest) {
        if (ticketPriceRequest.getPrice() <= 0) {
            throw new HttpBadRequest("Price must be greater than 0");
        }
        if (ticketPriceRequest.getStartTime().after(ticketPriceRequest.getEndTime())) {
            throw new HttpBadRequest("Start time must be before end time");
        }

        if (ticketPriceRepository.existsOverlapping(
                ticketPriceRequest.getTypeSeat(),
                ticketPriceRequest.getTypeMovie(),
                ticketPriceRequest.getTypeDay(),
                ticketPriceRequest.getEndTime(),
                ticketPriceRequest.getStartTime()
        )) {
            throw new HttpConflict("A ticket price for the same seat type, movie type, and day type with an overlapping time range already exists and has not been deleted.");
        }

        TicketPrice ticketPrice = TicketPrice.builder()
                .typeSeat(ticketPriceRequest.getTypeSeat())
                .typeMovie(ticketPriceRequest.getTypeMovie())
                .price(ticketPriceRequest.getPrice())
                .typeDay(ticketPriceRequest.getTypeDay())
                .startTime(ticketPriceRequest.getStartTime())
                .endTime(ticketPriceRequest.getEndTime())
                .isDeleted(false)
                .build();

        ticketPrice = ticketPriceRepository.save(ticketPrice);
        return convertToResponse(ticketPrice);
    }

    @Override
    public TicketPriceResponse update(Long id, TicketPriceUpdateRequest ticketPriceRequest) {
        if (ticketPriceRequest.getPrice() <= 0) {
            throw new HttpBadRequest("Price must be greater than 0");
        }
        if (ticketPriceRequest.getStartTime().after(ticketPriceRequest.getEndTime())) {
            throw new HttpBadRequest("Start time must be before end time");
        }

        TicketPrice ticketPrice = ticketPriceRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new HttpNotFound("Ticket price with id not found: " + id));

        if (ticketPriceRepository.existsOverlappingExcludingId(
                ticketPriceRequest.getTypeSeat(),
                ticketPriceRequest.getTypeMovie(),
                ticketPriceRequest.getTypeDay(),
                ticketPriceRequest.getEndTime(),
                ticketPriceRequest.getStartTime(),
                id
        )) {
            throw new HttpConflict("A ticket price for the same seat type, movie type, and day type with an overlapping time range already exists and has not been deleted.");
        }

        ticketPrice.setTypeSeat(ticketPriceRequest.getTypeSeat());
        ticketPrice.setTypeMovie(ticketPriceRequest.getTypeMovie());
        ticketPrice.setPrice(ticketPriceRequest.getPrice());
        ticketPrice.setTypeDay(ticketPriceRequest.getTypeDay());
        ticketPrice.setStartTime(ticketPriceRequest.getStartTime());
        ticketPrice.setEndTime(ticketPriceRequest.getEndTime());

        ticketPrice = ticketPriceRepository.save(ticketPrice);
        return convertToResponse(ticketPrice);
    }

    @Override
    public void softDelete(Long id) {
        TicketPrice ticketPrice = ticketPriceRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new HttpNotFound("Ticket price with id not found: " + id));
        ticketPrice.setIsDeleted(true);
        ticketPrice.setDeletedAt(LocalDateTime.now());
        ticketPriceRepository.save(ticketPrice);
    }

    private TicketPriceResponse convertToResponse(TicketPrice ticketPrice) {
        return TicketPriceResponse.builder()
                .id(ticketPrice.getId())
                .typeSeat(ticketPrice.getTypeSeat())
                .typeMovie(ticketPrice.getTypeMovie())
                .price(ticketPrice.getPrice())
                .typeDay(ticketPrice.getTypeDay())
                .startTime(ticketPrice.getStartTime())
                .endTime(ticketPrice.getEndTime())
                .build();
    }
}