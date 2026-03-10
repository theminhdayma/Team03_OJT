package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.req.BannerRequestDTO;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.model.Banner;
import org.springframework.data.domain.Page;
public interface IBannerService {
    PagedResponse<Banner> getBanners(int page, String sort, String position, String dir);
    Banner createBanner(BannerRequestDTO bannerRequestDTO);
    void deleteBanner(Long bannerId);
}
