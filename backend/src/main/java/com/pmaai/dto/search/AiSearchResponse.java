package com.pmaai.dto.search;

import com.pmaai.dto.memory.MemoryResponse;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class AiSearchResponse {
    private String query;
    private String answer;
    private boolean aiGenerated;
    private List<MemoryResponse> matchedMemories;
}
