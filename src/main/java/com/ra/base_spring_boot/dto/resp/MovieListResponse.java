package com.ra.base_spring_boot.dto.resp;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MovieListResponse {
    private String type;
    private Long totalMovies;
    private List<String> titles;
}