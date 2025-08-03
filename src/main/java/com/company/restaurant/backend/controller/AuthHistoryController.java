package com.company.restaurant.backend.controller;

import com.company.restaurant.backend.dto.AuthHistoryDTO;
import com.company.restaurant.backend.service.AuthHistoryService;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/auth-history")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class AuthHistoryController {

    private final AuthHistoryService authHistoryService;

    public AuthHistoryController(AuthHistoryService authHistoryService) {
        this.authHistoryService = authHistoryService;
    }

    @GetMapping
    public Page<AuthHistoryDTO> getAuthHistory(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long statusId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdAfter,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdBefore,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        return authHistoryService.getHistory(userId, statusId, createdAfter, createdBefore, page, size, sortBy, direction);
    }
}
