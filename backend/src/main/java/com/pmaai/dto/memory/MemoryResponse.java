package com.pmaai.dto.memory;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class MemoryResponse {
    private Long id;
    private String title;
    private String content;
    private String tags;
    private List<String> tagList;
    private LocalDateTime createdAt;
}
