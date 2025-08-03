package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.Status.StatusDTO;
import com.company.restaurant.backend.model.Status;
import com.company.restaurant.backend.model.StatusType;
import com.company.restaurant.backend.repository.StatusRepository;
import com.company.restaurant.backend.repository.StatusTypeRepository;
import com.company.restaurant.backend.service.StatusService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;


import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class StatusServiceImpl implements StatusService {

    private static final Logger logger = LoggerFactory.getLogger(StatusServiceImpl.class);

    private final StatusRepository statusRepository;
    private final StatusTypeRepository statusTypeRepository;

    public StatusServiceImpl(StatusRepository statusRepository, StatusTypeRepository statusTypeRepository) {
        this.statusRepository = statusRepository;
        this.statusTypeRepository = statusTypeRepository;
    }

    @Override
    @Transactional
    @CacheEvict(value = {"statuses", "statusById", "statusByType"}, allEntries = true)
    public StatusDTO createStatus(StatusDTO statusDTO) {
        StatusType statusType = statusTypeRepository.findById(statusDTO.statusTypeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "StatusType не найден"));

        boolean exists = statusRepository.findByStatusTypeId(statusType.getId()).stream()
                .anyMatch(status -> status.getContent().equalsIgnoreCase(statusDTO.content()));

        if (exists) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Статус с таким содержанием и типом уже существует");
        }

        Status status = new Status();
        status.setContent(statusDTO.content());
        status.setStatusType(statusType);

        status = statusRepository.save(status);
        logger.info("Создан статус: {} для типа {}", status.getContent(), statusType.getName());
        return new StatusDTO(status.getId(), status.getContent(), status.getStatusType().getId());
    }

    @Override
    @Cacheable("statuses")
    public Page<StatusDTO> getAllStatuses(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        PageRequest pageable = PageRequest.of(page, size, sort);

        return statusRepository.findAll(pageable)
                .map(status -> new StatusDTO(status.getId(), status.getContent(), status.getStatusType().getId()));
    }

    @Override
    @Cacheable(value = "statusByType", key = "#statusTypeId")
    public Page<StatusDTO> getStatusesByStatusType(Long statusTypeId, int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        PageRequest pageable = PageRequest.of(page, size, sort);

        return statusRepository.findByStatusTypeId(statusTypeId, pageable)
                .map(status -> new StatusDTO(status.getId(), status.getContent(), status.getStatusType().getId()));
    }


    @Override
    @Cacheable(value = "statusById", key = "#id")
    public Optional<StatusDTO> getStatusById(Long id) {
        return statusRepository.findById(id)
                .map(status -> new StatusDTO(status.getId(), status.getContent(), status.getStatusType().getId()));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"statuses", "statusById", "statusByType"}, allEntries = true)
    public StatusDTO updateStatus(Long id, StatusDTO statusDTO) {
        return statusRepository.findById(id)
                .map(existingStatus -> {
                    StatusType statusType = statusTypeRepository.findById(statusDTO.statusTypeId())
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "StatusType не найден"));

                    boolean exists = statusRepository.findByStatusTypeId(statusType.getId()).stream()
                            .anyMatch(status -> !status.getId().equals(id) &&
                                    status.getContent().equalsIgnoreCase(statusDTO.content()));

                    if (exists) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Статус с таким содержанием и типом уже существует");
                    }

                    existingStatus.setContent(statusDTO.content());
                    existingStatus.setStatusType(statusType);
                    statusRepository.save(existingStatus);

                    logger.info("Обновлен статус: {} (ID: {})", existingStatus.getContent(), existingStatus.getId());
                    return new StatusDTO(existingStatus.getId(), existingStatus.getContent(), existingStatus.getStatusType().getId());
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Статус не найден"));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"statuses", "statusById", "statusByType"}, allEntries = true)
    public void deleteStatus(Long id) {
        Status status = statusRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Статус не найден"));

        if (!status.getBookings().isEmpty() ||
                !status.getOrders().isEmpty() ||
                !status.getClientRequests().isEmpty() ||
                !status.getTables().isEmpty() ||
                !status.getOrderHistoriesOld().isEmpty() ||
                !status.getOrderHistoriesNew().isEmpty() ||
                !status.getAuthHistoryRecords().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя удалить статус, так как он используется в системе");
        }

        statusRepository.deleteById(id);
        logger.info("Удален статус ID: {}", id);
    }
}
