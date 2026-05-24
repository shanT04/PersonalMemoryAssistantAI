package com.pmaai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.pmaai.dto.memory.MemoryResponse;
import com.pmaai.dto.search.AiSearchResponse;
import com.pmaai.entity.Memory;
import com.pmaai.util.MemoryMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AIService {

    private static final Logger log = LoggerFactory.getLogger(AIService.class);

    private final MemoryService memoryService;
    private final SearchHistoryService searchHistoryService;
    private final RateLimitingService rateLimitingService;
    private final RestClient restClient;

    @Value("${app.openai.api-key:}")
    private String openAiApiKey;

    @Value("${app.openai.model:gpt-4o-mini}")
    private String openAiModel;

    @Value("${app.openai.base-url:https://api.openai.com/v1}")
    private String openAiBaseUrl;

    public AiSearchResponse answerQuery(Long userId, String query) {
        rateLimitingService.validateAiQuota(userId);

        List<Memory> relevantMemories = memoryService.findRelevantMemories(userId, query);
        List<MemoryResponse> matchedMemories = relevantMemories.stream()
            .map(MemoryMapper::toResponse)
            .toList();

        boolean aiGenerated = false;
        String answer;
        try {
            if (openAiApiKey == null || openAiApiKey.isBlank()) {
                answer = buildFallbackSummary(query, relevantMemories);
            } else {
                answer = requestOpenAi(query, relevantMemories);
                aiGenerated = true;
            }
        } catch (Exception ex) {
            log.warn("AI call failed, using fallback: {}", ex.getMessage());
            answer = buildFallbackSummary(query, relevantMemories);
        }

        searchHistoryService.save(userId, query, answer);
        return AiSearchResponse.builder()
            .query(query)
            .answer(answer)
            .aiGenerated(aiGenerated)
            .matchedMemories(matchedMemories)
            .build();
    }

    private String requestOpenAi(String query, List<Memory> memories) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", openAiModel);
        requestBody.put("input", List.of(
            Map.of(
                "role", "system",
                "content", List.of(Map.of(
                    "type", "input_text",
                    "text", "You are a personal memory assistant. Answer only using the supplied memories. If details are missing, say so explicitly."
                ))
            ),
            Map.of(
                "role", "user",
                "content", List.of(Map.of(
                    "type", "input_text",
                    "text", "User query: " + query + "\n\nMemories:\n" + formatMemories(memories)
                ))
            )
        ));

        JsonNode response = restClient.post()
            .uri(openAiBaseUrl + "/responses")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + openAiApiKey)
            .contentType(MediaType.APPLICATION_JSON)
            .body(requestBody)
            .retrieve()
            .body(JsonNode.class);

        String outputText = extractOutputText(response);
        if (outputText.isBlank()) {
            throw new IllegalStateException("OpenAI response did not contain text output");
        }
        return outputText;
    }

    private String buildFallbackSummary(String query, List<Memory> memories) {
        if (memories.isEmpty()) {
            return "I could not find any stored memories related to \"" + query + "\" yet.";
        }

        String bullets = memories.stream()
            .limit(5)
            .map(memory -> String.format(
                "- %s (%s): %s",
                memory.getTitle(),
                memory.getCreatedAt() != null ? memory.getCreatedAt().toLocalDate() : LocalDateTime.now().toLocalDate(),
                trim(memory.getContent())
            ))
            .collect(Collectors.joining("\n"));

        return "Here is a grounded summary based on your saved memories:\n" + bullets;
    }

    private String formatMemories(List<Memory> memories) {
        return memories.stream()
            .map(memory -> String.format(
                "Title: %s\nTags: %s\nCreated: %s\nContent: %s",
                memory.getTitle(),
                memory.getTags(),
                memory.getCreatedAt(),
                memory.getContent()
            ))
            .collect(Collectors.joining("\n\n"));
    }

    private String trim(String content) {
        return content.length() > 180 ? content.substring(0, 180) + "..." : content;
    }

    private String extractOutputText(JsonNode response) {
        JsonNode direct = response.path("output_text");
        if (direct.isTextual() && !direct.asText().isBlank()) {
            return direct.asText();
        }

        if (response.path("output").isArray()) {
            StringBuilder builder = new StringBuilder();
            for (JsonNode outputNode : response.path("output")) {
                JsonNode contentArray = outputNode.path("content");
                if (!contentArray.isArray()) {
                    continue;
                }
                for (JsonNode contentNode : contentArray) {
                    String text = contentNode.path("text").asText("");
                    if (!text.isBlank()) {
                        if (builder.length() > 0) {
                            builder.append("\n");
                        }
                        builder.append(text);
                    }
                }
            }
            return builder.toString().trim();
        }

        return "";
    }
}
