package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.AuthHistoryDTO;
import com.company.restaurant.backend.model.AuthHistory;
import com.company.restaurant.backend.model.Status;
import com.company.restaurant.backend.model.StatusType;
import com.company.restaurant.backend.model.User;
import com.company.restaurant.backend.repository.AuthHistoryRepository;
import com.company.restaurant.backend.repository.StatusRepository;
import com.company.restaurant.backend.repository.StatusTypeRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.persistence.criteria.Predicate;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Instant;


@Service
public class AuthHistoryService {

    private final AuthHistoryRepository authHistoryRepository;
    private final StatusRepository statusRepository;
    private final StatusTypeRepository statusTypeRepository;

    public AuthHistoryService(AuthHistoryRepository authHistoryRepository, StatusRepository statusRepository, StatusTypeRepository statusTypeRepository) {
        this.authHistoryRepository = authHistoryRepository;
        this.statusRepository = statusRepository;
        this.statusTypeRepository = statusTypeRepository;
    }

    public void logEvent(User user, String eventName) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

        StatusType statusType = statusTypeRepository.findByName("AUTH_EVENT")
                .orElseThrow(() -> new RuntimeException("Тип статуса 'AUTH_EVENT' не найден"));

        Status status = statusRepository.findByContentAndStatusType(eventName, statusType)
                .orElseThrow(() -> new RuntimeException("Статус не найден"));

        AuthHistory history = new AuthHistory();
        history.setUser(user);
        history.setStatus(status);
        history.setIpAddress(request.getRemoteAddr());
        history.setUserAgent(request.getHeader("User-Agent"));
        history.setCreatedAt(Instant.now());

        authHistoryRepository.save(history);
    }

    public Page<AuthHistoryDTO> getHistory(Long userId, Long statusId, Instant after, Instant before, int page, int size, String sortBy, String direction) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(direction), sortBy));
        return authHistoryRepository.findAll((root, query, cb) -> {
            Predicate p = cb.conjunction();
            if (userId != null) p = cb.and(p, cb.equal(root.get("user").get("id"), userId));
            if (statusId != null) p = cb.and(p, cb.equal(root.get("status").get("id"), statusId));
            if (after != null) p = cb.and(p, cb.greaterThanOrEqualTo(root.get("createdAt"), after));
            if (before != null) p = cb.and(p, cb.lessThanOrEqualTo(root.get("createdAt"), before));
            return p;
        }, pageable).map(this::toDto);
    }

    private AuthHistoryDTO toDto(AuthHistory entity) {
        AuthHistoryDTO dto = new AuthHistoryDTO();
        dto.setId(entity.getId());
        dto.setUserId(entity.getUser().getId());
        dto.setUserName(entity.getUser().getFirstName() + " " + entity.getUser().getLastName());
        dto.setIpAddress(entity.getIpAddress());
        dto.setUserAgent(entity.getUserAgent());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setStatusName(entity.getStatus().getContent());
        return dto;
    }

}
