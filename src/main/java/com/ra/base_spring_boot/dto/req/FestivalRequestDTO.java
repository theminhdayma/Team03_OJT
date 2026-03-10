package com.ra.base_spring_boot.dto.req;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FestivalRequestDTO {
    @NotBlank(message = "Title cannot be blank")
    private String title;

    private MultipartFile imageFile;

    @NotNull(message = "Start time cannot be blank")
    @Schema(type = "string", pattern = "dd-MM-yyyy HH:mm:ss", example = "2025-08-25T07:07:57.824")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
    private LocalDateTime startTime;

    @NotNull(message = "End time cannot be blank")
    @Schema(type = "string", pattern = "dd-MM-yyyy HH:mm:ss", example = "2025-09-25T07:07:57.824")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
    private LocalDateTime endTime;
}