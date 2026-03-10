package com.ra.base_spring_boot.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TheaterMovieStatsResponse {
    private Long theaterId;
    private String theaterName;
    private PagedResponse<MovieStatsResponse> movies;
}
