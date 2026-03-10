package com.ra.base_spring_boot.dto.req;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ra.base_spring_boot.model.constants.MovieType;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MovieRequestDTO {
    @NotNull(message =  "Title cannot be null")
    private String title;
    @NotNull(message = "Description cannot be null")
    private String description;
    @NotNull(message = "Author cannot be null")
    private String author;
    @NotNull (message = "Image URL cannot be null")
    private MultipartFile image;
    @NotNull (message = "Trailer file cannot be null")
    private MultipartFile trailer;
    @NotNull(message = "Movie type cannot be null")
    private MovieType movieType;
    @NotNull (message = "Duration cannot be null")
    private Integer duration;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @NotNull (message = "Release date cannot be null")
    @Past(message = "release date must not in past ")
    private LocalDateTime releaseDate;
    private List<Long> genreIds;
}
