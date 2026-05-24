package com.pmaai.controller;

import com.pmaai.dto.memory.MemoryRequest;
import com.pmaai.dto.memory.MemoryResponse;
import com.pmaai.dto.memory.PagedResponse;
import com.pmaai.service.MemoryService;
import com.pmaai.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/memories")
@RequiredArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origin}")
public class MemoryController {

    private final MemoryService memoryService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemoryResponse createMemory(@Valid @RequestBody MemoryRequest request) {
        return memoryService.createMemory(SecurityUtils.currentUser().getId(), request);
    }

    @PutMapping("/{memoryId}")
    public MemoryResponse updateMemory(@PathVariable Long memoryId, @Valid @RequestBody MemoryRequest request) {
        return memoryService.updateMemory(SecurityUtils.currentUser().getId(), memoryId, request);
    }

    @DeleteMapping("/{memoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMemory(@PathVariable Long memoryId) {
        memoryService.deleteMemory(SecurityUtils.currentUser().getId(), memoryId);
    }

    @GetMapping
    public PagedResponse<MemoryResponse> listMemories(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(required = false) String tag
    ) {
        return memoryService.listMemories(SecurityUtils.currentUser().getId(), page, size, tag);
    }

    @GetMapping("/search")
    public List<MemoryResponse> searchByKeyword(@RequestParam String keyword) {
        return memoryService.searchByKeyword(SecurityUtils.currentUser().getId(), keyword);
    }
}
