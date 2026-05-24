package com.pmaai.repository;

import com.pmaai.entity.Memory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface MemoryRepository extends JpaRepository<Memory, Long> {

    Page<Memory> findByUser_Id(Long userId, Pageable pageable);

    Page<Memory> findByUser_IdAndTagsContainingIgnoreCase(Long userId, String tag, Pageable pageable);

    @Query("""
        select m from Memory m
        where m.user.id = :userId
        and (
            lower(m.title) like lower(concat('%', :keyword, '%'))
            or lower(m.content) like lower(concat('%', :keyword, '%'))
            or lower(m.tags) like lower(concat('%', :keyword, '%'))
        )
        order by m.createdAt desc
        """)
    List<Memory> searchRelevantMemories(@Param("userId") Long userId, @Param("keyword") String keyword);

    List<Memory> findTop10ByUser_IdAndCreatedAtAfterOrderByCreatedAtDesc(Long userId, LocalDateTime createdAfter);

    List<Memory> findTop10ByUser_IdOrderByCreatedAtDesc(Long userId);
}
