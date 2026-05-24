package com.pmaai.service;

import com.pmaai.dto.memory.PagedResponse;
import com.pmaai.dto.search.SearchHistoryResponse;
import com.pmaai.entity.SearchHistory;
import com.pmaai.entity.User;
import com.pmaai.exception.ResourceNotFoundException;
import com.pmaai.repository.SearchHistoryRepository;
import com.pmaai.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SearchHistoryService {

    private final SearchHistoryRepository searchHistoryRepository;
    private final UserRepository userRepository;

    @Transactional
    public void save(Long userId, String query, String answer) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        searchHistoryRepository.save(SearchHistory.builder()
            .user(user)
            .query(query)
            .aiResponse(answer)
            .build());
    }

    @Transactional(readOnly = true)
    public PagedResponse<SearchHistoryResponse> list(Long userId, int page, int size) {
        Page<SearchHistory> result = searchHistoryRepository.findByUser_IdOrderByCreatedAtDesc(
            userId,
            PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        );

        return PagedResponse.<SearchHistoryResponse>builder()
            .content(result.getContent().stream().map(history -> SearchHistoryResponse.builder()
                .id(history.getId())
                .query(history.getQuery())
                .aiResponse(history.getAiResponse())
                .createdAt(history.getCreatedAt())
                .build()).toList())
            .page(result.getNumber())
            .size(result.getSize())
            .totalElements(result.getTotalElements())
            .totalPages(result.getTotalPages())
            .first(result.isFirst())
            .last(result.isLast())
            .build();
    }
}
