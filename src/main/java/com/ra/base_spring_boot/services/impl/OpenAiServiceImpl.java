package com.ra.base_spring_boot.services.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ra.base_spring_boot.dto.AiGeneratedNews;
import com.ra.base_spring_boot.dto.req.NewsRequestDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.HttpNotFound;
import com.ra.base_spring_boot.model.Festival;
import com.ra.base_spring_boot.repository.IFestivalRepository;
import com.ra.base_spring_boot.services.IOpenAiService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class OpenAiServiceImpl implements IOpenAiService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final IFestivalRepository festivalRepository;

    @Value("${cloudinary.openai.api.key}")
    private String apiKey;

    private static final String OPENAI_API_URL = "https://api.groq.com/openai/v1/chat/completions";

    private final Map<Long, Set<String>> generatedContentCache = new ConcurrentHashMap<>();

    @Override
    public String generateUniqueText(Long festivalId, String prompt) {
        validateId(festivalId);
        Set<String> existing = generatedContentCache.computeIfAbsent(festivalId, k -> new HashSet<>());

        int retryCount = 0;
        final int MAX_RETRIES = 5;

        while (retryCount < MAX_RETRIES) {
            long seed = System.currentTimeMillis();
            String modifiedPrompt = prompt + "\nViết lại nội dung với phong cách mới, lần thứ " + retryCount;

            String rawContent = callOpenAiApi(modifiedPrompt, seed);

            int startIndex = rawContent.indexOf("{");
            int endIndex = rawContent.lastIndexOf("}");

            if (startIndex == -1 || endIndex == -1 || endIndex <= startIndex) {
                retryCount++;
                continue;
            }

            String cleanJson = rawContent.substring(startIndex, endIndex + 1);

            try {
                AiGeneratedNews result = objectMapper.readValue(cleanJson, AiGeneratedNews.class);
                String hashKey = result.getTitle().trim() + "::" + result.getContent().trim();

                if (!existing.contains(hashKey)) {
                    existing.add(hashKey);
                    return cleanJson;
                }
            } catch (Exception e) {
            }

            retryCount++;
        }

        throw new HttpBadRequest("Không thể tạo nội dung mới không trùng lặp sau 5 lần thử.");
    }

    @Override
    public NewsRequestDTO generateNewsContent(Long festivalId) {
        validateId(festivalId);
        Festival festival = festivalRepository.findById(festivalId)
                .orElseThrow(() -> new HttpNotFound("Lễ hội không tìm thấy với id: " + festivalId));

        String prompt = """
            Viết một bài tin tức ngắn gọn nhưng hấp dẫn bằng tiếng Việt về lễ hội "%s".
            
            Yêu cầu:
            - Luôn tạo tiêu đề và nội dung mới, sáng tạo, KHÁC VỚI LẦN TRƯỚC.
            - Không được trùng lặp nội dung ở bất kỳ phần nào.
            - Nội dung nên thu hút, dễ đọc, giàu cảm xúc hoặc gợi tò mò.
            - KHÔNG thêm mô tả hay chú thích nào ngoài JSON hợp lệ.
            
            Trả về duy nhất đoạn JSON theo đúng định dạng sau:
            
            {
              "title": "Tiêu đề hấp dẫn, không trùng lặp",
              "content": "Nội dung chi tiết, cuốn hút, không lặp lại, có thể kể chuyện, mô tả, gợi hình ảnh về lễ hội."
            }
            """.formatted(festival.getTitle());

        String generatedJson = generateUniqueText(festivalId, prompt);

        try {
            int startIndex = generatedJson.indexOf("{");
            int endIndex = generatedJson.lastIndexOf("}");

            if (startIndex == -1 || endIndex == -1 || endIndex <= startIndex) {
                throw new HttpBadRequest("Không tìm thấy JSON hợp lệ trong phản hồi từ AI.");
            }

            String cleanJson = generatedJson.substring(startIndex, endIndex + 1);
            AiGeneratedNews generated = objectMapper.readValue(cleanJson, AiGeneratedNews.class);

            NewsRequestDTO dto = new NewsRequestDTO();
            dto.setFestivalId(festivalId);
            dto.setTitle(generated.getTitle());
            dto.setContent(generated.getContent());

            return dto;
        } catch (Exception e) {
            throw new HttpBadRequest("Không thể parse nội dung được tạo: " + e.getMessage());
        }
    }

    private String callOpenAiApi(String prompt, long seed) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> requestBody = Map.of(
                "model", "llama-3.3-70b-versatile",
                "temperature", 1.0,
                "top_p", 0.9,
                "frequency_penalty", 0.5,
                "presence_penalty", 0.6,
                "max_tokens", 1024,
                "n", 1,
                "seed", seed,
                "messages", List.of(
                        Map.of("role", "system", "content", "Bạn là chuyên gia viết bài marketing. Trả về JSON: { \"title\": \"tiêu đề hấp dẫn\", \"content\": \"nội dung chi tiết\" }"),
                        Map.of("role", "user", "content", prompt)
                )
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(OPENAI_API_URL, request, Map.class);

        List choices = (List) response.getBody().get("choices");
        Map firstChoice = (Map) choices.get(0);
        Map message = (Map) firstChoice.get("message");

        return message.get("content").toString();
    }

    private void validateId(Long id) {
        if (id == null || id <= 0) {
            throw new HttpBadRequest("Festival ID must be a valid number");
        }
    }
}