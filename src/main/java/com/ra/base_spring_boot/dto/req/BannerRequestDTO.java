package com.ra.base_spring_boot.dto.req;

import com.ra.base_spring_boot.model.constants.BannerType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BannerRequestDTO {
    private String url;

    private MultipartFile imageFile;

    @NotNull(message = "Banner type is required")
    private BannerType bannerType;
    @NotBlank(message = "Position is required")
    private String position;
}
