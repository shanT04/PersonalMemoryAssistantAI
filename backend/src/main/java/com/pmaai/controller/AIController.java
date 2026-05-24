package com.pmaai.controller;

import com.pmaai.dto.memory.PagedResponse;
import com.pmaai.dto.search.AiSearchRequest;
import com.pmaai.dto.search.AiSearchResponse;
import com.pmaai.dto.search.SearchHistoryResponse;
import com.pmaai.service.AIService;
import com.pmaai.service.SearchHistoryService;
import com.pmaai.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origin}")
public class AIController {

    private final AIService aiService;
    private final SearchHistoryService searchHistoryService;

    @PostMapping("/search")
    public AiSearchResponse ask(@Valid @RequestBody AiSearchRequest request) {
        return aiService.answerQuery(SecurityUtils.currentUser().getId(), request.getQuery());
    }

    @GetMapping("/history")
    public PagedResponse<SearchHistoryResponse> history(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        return searchHistoryService.list(SecurityUtils.currentUser().getId(), page, size);
    }
}
