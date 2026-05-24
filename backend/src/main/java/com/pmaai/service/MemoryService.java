package com.pmaai.service;

import com.pmaai.dto.memory.MemoryRequest;
import com.pmaai.dto.memory.MemoryResponse;
import com.pmaai.dto.memory.PagedResponse;
import com.pmaai.entity.Memory;
import com.pmaai.entity.User;
import com.pmaai.exception.ResourceNotFoundException;
import com.pmaai.repository.MemoryRepository;
import com.pmaai.repository.UserRepository;
import com.pmaai.util.MemoryMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MemoryService {

    private static final Logger log = LoggerFactory.getLogger(MemoryService.class);

    private final MemoryRepository memoryRepository;
    private final UserRepository userRepository;

    @Transactional
    public MemoryResponse createMemory(Long userId, MemoryRequest request) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Memory memory = memoryRepository.save(Memory.builder()
            .user(user)
            .title(request.getTitle())
            .content(request.getContent())
            .tags(normalizeTags(request.getTags()))
            .build());

        log.info("Created memory {} for user {}", memory.getId(), userId);
        return MemoryMapper.toResponse(memory);
    }

    @Transactional
    public MemoryResponse updateMemory(Long userId, Long memoryId, MemoryRequest request) {
        Memory memory = getOwnedMemory(userId, memoryId);
        memory.setTitle(request.getTitle());
        memory.setContent(request.getContent());
        memory.setTags(normalizeTags(request.getTags()));
        log.info("Updated memory {} for user {}", memoryId, userId);
        return MemoryMapper.toResponse(memoryRepository.save(memory));
    }

    @Transactional
    public void deleteMemory(Long userId, Long memoryId) {
        Memory memory = getOwnedMemory(userId, memoryId);
        memoryRepository.delete(memory);
        log.info("Deleted memory {} for user {}", memoryId, userId);
    }

    @Transactional(readOnly = true)
    public PagedResponse<MemoryResponse> listMemories(Long userId, int page, int size, String tag) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Memory> memoryPage = (tag == null || tag.isBlank())
            ? memoryRepository.findByUser_Id(userId, pageable)
            : memoryRepository.findByUser_IdAndTagsContainingIgnoreCase(userId, tag, pageable);

        return PagedResponse.<MemoryResponse>builder()
            .content(memoryPage.getContent().stream().map(MemoryMapper::toResponse).toList())
            .page(memoryPage.getNumber())
            .size(memoryPage.getSize())
            .totalElements(memoryPage.getTotalElements())
            .totalPages(memoryPage.getTotalPages())
            .first(memoryPage.isFirst())
            .last(memoryPage.isLast())
            .build();
    }

    @Transactional(readOnly = true)
    public List<MemoryResponse> searchByKeyword(Long userId, String keyword) {
        return memoryRepository.searchRelevantMemories(userId, keyword)
            .stream()
            .limit(12)
            .map(MemoryMapper::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<Memory> findRelevantMemories(Long userId, String query) {
        String normalized = query.toLowerCase();
        if (normalized.contains("last week")) {
            List<Memory> recent = memoryRepository.findTop10ByUser_IdAndCreatedAtAfterOrderByCreatedAtDesc(
                userId,
                LocalDateTime.now().minusDays(7)
            );
            if (!recent.isEmpty()) {
                return recent;
            }
        }
        List<Memory> keywordResults = memoryRepository.searchRelevantMemories(userId, query);
        if (!keywordResults.isEmpty()) {
            return keywordResults.stream().limit(12).toList();
        }
        return memoryRepository.findTop10ByUser_IdOrderByCreatedAtDesc(userId);
    }

    private Memory getOwnedMemory(Long userId, Long memoryId) {
        Memory memory = memoryRepository.findById(memoryId)
            .orElseThrow(() -> new ResourceNotFoundException("Memory not found"));
        if (!memory.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Memory not found");
        }
        return memory;
    }

    private String normalizeTags(String tags) {
        return String.join(", ", MemoryMapper.splitTags(tags));
    }
}
