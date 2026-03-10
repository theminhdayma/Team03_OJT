package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.req.NewsRequestDTO;

public interface IOpenAiService {
    String generateUniqueText(Long festivalId, String prompt);

    NewsRequestDTO generateNewsContent(Long festivalId);
}