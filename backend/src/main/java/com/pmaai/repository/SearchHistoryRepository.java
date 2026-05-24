package com.pmaai.repository;

import com.pmaai.entity.SearchHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {
    Page<SearchHistory> findByUser_IdOrderByCreatedAtDesc(Long userId, Pageable pageable);
}
