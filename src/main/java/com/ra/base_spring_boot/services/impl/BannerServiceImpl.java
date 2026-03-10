package com.ra.base_spring_boot.services.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.ra.base_spring_boot.dto.req.BannerRequestDTO;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.dto.resp.Pagination;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.HttpNotFound;
import com.ra.base_spring_boot.model.Banner;
import com.ra.base_spring_boot.repository.IBannerRepository;
import com.ra.base_spring_boot.services.IBannerService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class BannerServiceImpl implements IBannerService{
    private final IBannerRepository bannerRepository;
    private final Cloudinary cloudinary;

    @Override
    public PagedResponse<Banner> getBanners(int page, String sort, String position, String dir) {
        Pageable pageable = PageRequest.of(
                page - 1,
                2,
                Sort.by(dir.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, sort)
        );

        Page<Banner> bannerPage;

        if (position != null && !position.trim().isEmpty()) {
            if (!bannerRepository.existsByPositionContainingIgnoreCase(position)) {
                throw new HttpNotFound("No banners found with position containing: " + position);
            }
            bannerPage = bannerRepository.findByPositionContainingIgnoreCaseAndIsDeletedFalse(position, pageable);
        } else {
            bannerPage = bannerRepository.findAllActive(pageable);
        }

        Pagination pagination = new Pagination(
                bannerPage.getNumber() + 1,
                bannerPage.getSize(),
                bannerPage.getTotalPages(),
                bannerPage.getTotalElements()
        );


        return new PagedResponse<>(bannerPage.getContent(), pagination);
    }


    @Override
    public Banner createBanner(BannerRequestDTO bannerRequestDTO) {
        String imageUrl = uploadImage(bannerRequestDTO.getImageFile());

        Banner banner = Banner.builder()
                .url(imageUrl != null ? imageUrl : bannerRequestDTO.getUrl())
                .bannerType(bannerRequestDTO.getBannerType())
                .position(bannerRequestDTO.getPosition())
                .isDeleted(false)
                .build();
        return bannerRepository.save(banner);
    }

    @Override
    public void deleteBanner(Long bannerId) {
        Banner banner = bannerRepository.findById(bannerId)
                .orElseThrow(() -> new HttpNotFound("No banner available with ID = " + bannerId));
        banner.setIsDeleted(true);
        banner.setDeletedAt(LocalDateTime.now());
        bannerRepository.save(banner);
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
