package com.ra.base_spring_boot.services.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.ra.base_spring_boot.dto.req.FestivalRequestDTO;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.dto.resp.Pagination;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.HttpNotFound;
import com.ra.base_spring_boot.model.Festival;
import com.ra.base_spring_boot.repository.IFestivalRepository;
import com.ra.base_spring_boot.services.IFestivalService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FestivalServiceImpl implements IFestivalService {
    private static final Logger log = LoggerFactory.getLogger(FestivalServiceImpl.class);

    private final IFestivalRepository festivalRepository;
    private final Cloudinary cloudinary;

    @Override
    public PagedResponse<Festival> getCurrentFestivals(Pageable pageable) {
        LocalDateTime now = LocalDateTime.now();
        Page<Festival> festivalPage = festivalRepository.findByStartTimeBeforeAndEndTimeAfterAndIsDeletedFalse(now, now, pageable);
        return new PagedResponse<>(
                festivalPage.getContent(),
                new Pagination(
                        festivalPage.getNumber(),
                        festivalPage.getSize(),
                        festivalPage.getTotalPages(),
                        festivalPage.getTotalElements()
                )
        );
    }

    @Override
    public PagedResponse<Festival> searchFestivals(String keyword, Pageable pageable) {
        Page<Festival> festivalPage = festivalRepository.findByTitleContainingIgnoreCaseAndIsDeletedFalse(keyword, pageable);
        return new PagedResponse<>(
                festivalPage.getContent(),
                new Pagination(
                        festivalPage.getNumber(),
                        festivalPage.getSize(),
                        festivalPage.getTotalPages(),
                        festivalPage.getTotalElements()
                )
        );
    }

    @Override
    public Festival getFestivalDetails(Long festivalId) {
        Festival festival = festivalRepository.findByIdAndIsDeletedFalse(festivalId)
                .orElseThrow(() -> new HttpNotFound("Festival not found with id: " + festivalId));
        return festival;
    }

    @Override
    public Festival createFestival(FestivalRequestDTO festivalRequestDTO) {
        festivalRepository.findByTitle(festivalRequestDTO.getTitle())
                .filter(f -> !f.getIsDeleted())
                .ifPresent(f -> {
                    throw new HttpBadRequest("Festival with the title '" + festivalRequestDTO.getTitle() + "' already exists");
                });

        String imageUrl = uploadImage(festivalRequestDTO.getImageFile());

        if (festivalRequestDTO.getImageFile() == null || festivalRequestDTO.getImageFile().isEmpty()) {
            throw new HttpBadRequest("Image file is required and cannot be empty.");
        }

        if (festivalRequestDTO.getStartTime() == null || festivalRequestDTO.getEndTime() == null || festivalRequestDTO.getStartTime().isAfter(festivalRequestDTO.getEndTime())) {
            throw new HttpBadRequest("Start time must be before end time.");
        }

        Festival festival = Festival.builder()
                .title(festivalRequestDTO.getTitle().trim().replaceAll("\\s+", " "))
                .image(imageUrl)
                .startTime(festivalRequestDTO.getStartTime())
                .endTime(festivalRequestDTO.getEndTime())
                .isDeleted(false)
                .build();

        return festivalRepository.save(festival);
    }

    @Override
    public Festival updateFestival(Long festivalId, FestivalRequestDTO festivalRequestDTO) {
        Festival festival = festivalRepository.findByIdAndIsDeletedFalse(festivalId)
                .orElseThrow(() -> new HttpNotFound("Festival not found with id: " + festivalId));

        festivalRepository.findByTitle(festivalRequestDTO.getTitle())
                .filter(f -> !f.getIsDeleted() && !f.getId().equals(festivalId))
                .ifPresent(f -> {
                    throw new HttpBadRequest("Festival with the title '" + festivalRequestDTO.getTitle() + "' already exists");
                });

        String imageUrl = uploadImage(festivalRequestDTO.getImageFile());
        if (imageUrl != null) {
            festival.setImage(imageUrl);
        }

        if (festivalRequestDTO.getStartTime() == null || festivalRequestDTO.getEndTime() == null || festivalRequestDTO.getStartTime().isAfter(festivalRequestDTO.getEndTime())) {
            throw new HttpBadRequest("Start time must be before end time.");
        }

        festival.setTitle(festivalRequestDTO.getTitle());
        festival.setStartTime(festivalRequestDTO.getStartTime());
        festival.setEndTime(festivalRequestDTO.getEndTime());

        return festivalRepository.save(festival);
    }

    @Override
    public void softDeleteFestival(Long festivalId) {
        Festival festival = festivalRepository.findByIdAndIsDeletedFalse(festivalId)
                .orElseThrow(() -> new HttpNotFound("Festival not found with id: " + festivalId));
        festival.setIsDeleted(true);
        festival.setDeletedAt(LocalDateTime.now());
        festivalRepository.save(festival);
    }

    private String uploadImage(MultipartFile imageFile) {
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                Map uploadResult = cloudinary.uploader().upload(imageFile.getBytes(), ObjectUtils.emptyMap());
                String url = uploadResult.get("secure_url").toString();
                if (url == null || url.isEmpty()) {
                    throw new HttpBadRequest("Image upload failed: Empty URL");
                }
                return url;
            } catch (IOException e) {
                log.error("{} - Image upload failed: {}", LocalDateTime.now(), e.getMessage());
                throw new HttpBadRequest("Image upload failed");
            }
        }
        return null;
    }
}