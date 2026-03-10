package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.req.TicketPriceCreateRequest;
import com.ra.base_spring_boot.dto.req.TicketPriceRequestDTO;
import com.ra.base_spring_boot.dto.req.TicketPriceUpdateRequest;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.dto.resp.TicketPriceResponse;
import com.ra.base_spring_boot.model.TicketPrice;
import com.ra.base_spring_boot.model.constants.MovieType;
import com.ra.base_spring_boot.model.constants.SeatType;
import org.springframework.data.domain.Pageable;

public interface ITicketPriceService {
    PagedResponse<TicketPrice> getTicketPrices(SeatType typeSeat, MovieType typeMovie, Pageable pageable);
    PagedResponse<TicketPriceResponse> findAllPaged(String keyword, Pageable pageable);
    TicketPriceResponse findById(Long id);
    TicketPriceResponse create(TicketPriceCreateRequest ticketPriceRequest);
    TicketPriceResponse update(Long id, TicketPriceUpdateRequest ticketPriceRequest);
    void softDelete(Long id);
}