package com.pmaai.dto.search;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class SearchHistoryResponse {
    private Long id;
    private String query;
    private String aiResponse;
    private LocalDateTime createdAt;
}
