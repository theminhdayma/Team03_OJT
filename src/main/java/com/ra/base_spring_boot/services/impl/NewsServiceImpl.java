package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.req.NewsRequestDTO;
import com.ra.base_spring_boot.dto.req.NewsUpdateDTO;
import com.ra.base_spring_boot.dto.resp.NewsResponse;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.dto.resp.Pagination;
import com.ra.base_spring_boot.dto.resp.ScreenResponse;
import com.ra.base_spring_boot.exception.HttpNotFound;
import com.ra.base_spring_boot.model.Festival;
import com.ra.base_spring_boot.model.New;
import com.ra.base_spring_boot.model.Screen;
import com.ra.base_spring_boot.repository.IFestivalRepository;
import com.ra.base_spring_boot.repository.INewsRepository;
import com.ra.base_spring_boot.services.INewsService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NewsServiceImpl implements INewsService {
    private static final Logger log = LoggerFactory.getLogger(NewsServiceImpl.class);

    private final INewsRepository newsRepository;
    private final IFestivalRepository festivalRepository;

    @Override
    public PagedResponse<NewsResponse> getAllNews(int page,String title,String sortBy,String sortOrder) {
        Page<New> newsPage;
        Pageable pageable = PageRequest.of(page,2,sortOrder.equalsIgnoreCase("asc") ?
                Sort.by(sortBy).ascending(): Sort.by(sortBy).descending() );
        LocalDateTime now = LocalDateTime.now();
        if (title != null && !title.isEmpty()) {
            newsPage = newsRepository.findByTitleContainingIgnoreCaseAndFestivalActive(title, now, pageable);
        } else {
            newsPage = newsRepository.findAllByFestivalActive(now, pageable);
        }
        Page<NewsResponse> newsResponsePage = newsPage.map(this::convertToResponse);

        return new PagedResponse<>(
                newsResponsePage.getContent(),
                new Pagination(
                        newsResponsePage.getNumber(),
                        newsResponsePage.getSize(),
                        newsResponsePage.getTotalPages(),
                        newsResponsePage.getTotalElements()
                )
        );

    }

    @Override
    public NewsResponse createNews(NewsRequestDTO newsRequestDTO) {

        Festival festival = festivalRepository.findById(newsRequestDTO.getFestivalId())
                .orElseThrow(() -> new HttpNotFound("Festival not found with id: " + newsRequestDTO.getFestivalId()));

        New news = New.builder()
                .title(newsRequestDTO.getTitle())
                .content(newsRequestDTO.getContent())
                .festival(festival)
                .createdAt(LocalDateTime.now())
                .build();

        return convertToResponse(newsRepository.save(news)) ;
    }

    @Override
    public NewsResponse updateNews(Long id, NewsUpdateDTO newsRequestDTO) {
        New existingNews = newsRepository.findById(id)
                .orElseThrow(() -> new HttpNotFound("News not found with id: " + id));
        existingNews.setTitle(newsRequestDTO.getTitle());
        existingNews.setContent(newsRequestDTO.getContent());
        existingNews.setUpdatedAt(LocalDateTime.now());
        return convertToResponse(newsRepository.save(existingNews)) ;

    }

    @Override
    public void deleteNews(Long id) {
        New existingNews = newsRepository.findById(id)
                .orElseThrow(() -> new HttpNotFound("News not found with id: " + id));
        existingNews.setIsDeleted(true);
        existingNews.setDeletedAt(LocalDateTime.now());
        newsRepository.save(existingNews);

    }
    private NewsResponse convertToResponse(New news) {
        return NewsResponse.builder()
                .id(news.getId())
                .title( news.getTitle())
                .content(news.getContent())
                .createdAt(news.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .festivalId(news.getFestival().getId())
                .build();
    }
}