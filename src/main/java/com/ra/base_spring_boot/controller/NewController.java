package com.ra.base_spring_boot.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ra.base_spring_boot.dto.AiGeneratedNews;
import com.ra.base_spring_boot.dto.ResponseWrapper;
import com.ra.base_spring_boot.dto.req.NewsRequestDTO;
import com.ra.base_spring_boot.dto.req.NewsUpdateDTO;
import com.ra.base_spring_boot.dto.resp.NewsResponse;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.model.Festival;
import com.ra.base_spring_boot.repository.IFestivalRepository;
import com.ra.base_spring_boot.services.INewsService;
import com.ra.base_spring_boot.services.IOpenAiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/news")
@RequiredArgsConstructor
public class NewController {

    private final INewsService newsService;
    private final IOpenAiService openAiService;
    private final IFestivalRepository festivalRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    @GetMapping
    public ResponseEntity<ResponseWrapper<PagedResponse<NewsResponse>>> getAllNews(
            @RequestParam(required = false) String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortOrder)
    {
        return ResponseEntity.ok(
                ResponseWrapper.<PagedResponse<NewsResponse>>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(newsService.getAllNews(page, title, sortBy, sortOrder))
                        .message("News retrieved successfully")
                        .build()
        );
    }

    @PostMapping
    public ResponseEntity<ResponseWrapper<NewsResponse>> createNews(
            @Valid @RequestBody NewsRequestDTO newsRequestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ResponseWrapper.<NewsResponse>builder()
                        .status(HttpStatus.CREATED)
                        .code(HttpStatus.CREATED.value())
                        .data(newsService.createNews(newsRequestDTO))
                        .message("News created successfully")
                        .build()
        );
    }
    @PutMapping("/{id}")
    public ResponseEntity<ResponseWrapper<NewsResponse>> updateNews(
            @PathVariable Long id,
            @Valid @RequestBody NewsUpdateDTO newsRequestDTO) {
        return ResponseEntity.ok(
                ResponseWrapper.<NewsResponse>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(newsService.updateNews(id, newsRequestDTO))
                        .message("News updated successfully")
                        .build()
        );
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseWrapper<Void>> deleteNews(@PathVariable Long id) {
        newsService.deleteNews(id);
        return ResponseEntity.ok(
                ResponseWrapper.<Void>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(null)
                        .message("News deleted successfully")
                        .build()
        );
    }
    @GetMapping("/generate/{festivalId}")
    public ResponseEntity<ResponseWrapper<NewsRequestDTO>> generateNewsContent(@PathVariable Long festivalId) {
        return ResponseEntity.ok(
                ResponseWrapper.<NewsRequestDTO>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(openAiService.generateNewsContent(festivalId))
                        .message("News content generated successfully")
                        .build()
        );
    }
}
