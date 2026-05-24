package com.pmaai.util;

import com.pmaai.dto.memory.MemoryResponse;
import com.pmaai.entity.Memory;

import java.util.Arrays;
import java.util.List;

public final class MemoryMapper {

    private MemoryMapper() {
    }

    public static MemoryResponse toResponse(Memory memory) {
        return MemoryResponse.builder()
            .id(memory.getId())
            .title(memory.getTitle())
            .content(memory.getContent())
            .tags(memory.getTags())
            .tagList(splitTags(memory.getTags()))
            .createdAt(memory.getCreatedAt())
            .build();
    }

    public static List<String> splitTags(String tags) {
        return Arrays.stream(tags.split(","))
            .map(String::trim)
            .filter(tag -> !tag.isBlank())
            .toList();
    }
}
