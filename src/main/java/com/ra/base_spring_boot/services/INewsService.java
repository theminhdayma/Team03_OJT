package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.req.NewsRequestDTO;
import com.ra.base_spring_boot.dto.req.NewsUpdateDTO;
import com.ra.base_spring_boot.dto.resp.NewsResponse;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.model.New;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

public interface INewsService {
    PagedResponse<NewsResponse> getAllNews(int page,String title,String sortBy,String sortOrder);
    NewsResponse createNews(NewsRequestDTO newsRequestDTO);
    NewsResponse updateNews(Long id, NewsUpdateDTO newsRequestDTO);
    void deleteNews(Long id);
}