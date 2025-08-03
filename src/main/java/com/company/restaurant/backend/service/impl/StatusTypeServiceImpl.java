package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.Status.StatusTypeDTO;
import com.company.restaurant.backend.model.StatusType;
import com.company.restaurant.backend.repository.StatusRepository;
import com.company.restaurant.backend.repository.StatusTypeRepository;
import com.company.restaurant.backend.service.StatusTypeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class StatusTypeServiceImpl implements StatusTypeService {

    private static final Logger logger = LoggerFactory.getLogger(StatusTypeServiceImpl.class);

    private final StatusTypeRepository statusTypeRepository;
    private final StatusRepository statusRepository;

    public StatusTypeServiceImpl(StatusTypeRepository statusTypeRepository, StatusRepository statusRepository) {
        this.statusTypeRepository = statusTypeRepository;
        this.statusRepository = statusRepository;
    }

    @Override
    @Transactional
    @CacheEvict(value = {"statusTypes", "statusTypeById", "statusTypeByName"}, allEntries = true)
    public StatusTypeDTO createStatusType(StatusTypeDTO statusTypeDTO) {
        if (statusTypeRepository.findByName(statusTypeDTO.name()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Тип статуса с таким названием уже существует");
        }

        StatusType statusType = new StatusType();
        statusType.setName(statusTypeDTO.name());

        statusType = statusTypeRepository.save(statusType);
        logger.info("Создан новый тип статуса: {}", statusType.getName());
        return new StatusTypeDTO(statusType.getId(), statusType.getName());
    }

    @Override
    @Cacheable("statusTypes")
    public List<StatusTypeDTO> getAllStatusTypes() {
        return statusTypeRepository.findAll()
                .stream()
                .map(statusType -> new StatusTypeDTO(statusType.getId(), statusType.getName()))
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "statusTypeById", key = "#id")
    public Optional<StatusTypeDTO> getStatusTypeById(Long id) {
        return statusTypeRepository.findById(id)
                .map(statusType -> new StatusTypeDTO(statusType.getId(), statusType.getName()));
    }

    @Override
    @Cacheable(value = "statusTypeByName", key = "#name")
    public Optional<StatusTypeDTO> getStatusTypeByName(String name) {
        return statusTypeRepository.findByName(name)
                .map(statusType -> new StatusTypeDTO(statusType.getId(), statusType.getName()));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"statusTypes", "statusTypeById", "statusTypeByName"}, allEntries = true)
    public StatusTypeDTO updateStatusType(Long id, StatusTypeDTO statusTypeDTO) {
        return statusTypeRepository.findById(id)
                .map(existingType -> {
                    if (!existingType.getName().equalsIgnoreCase(statusTypeDTO.name()) &&
                            statusTypeRepository.findByName(statusTypeDTO.name()).isPresent()) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Тип статуса с таким названием уже существует");
                    }

                    existingType.setName(statusTypeDTO.name());
                    statusTypeRepository.save(existingType);
                    logger.info("Обновлен тип статуса (ID: {}): {}", existingType.getId(), existingType.getName());
                    return new StatusTypeDTO(existingType.getId(), existingType.getName());
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Тип статуса не найден"));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"statusTypes", "statusTypeById", "statusTypeByName"}, allEntries = true)
    public void deleteStatusType(Long id) {
        StatusType statusType = statusTypeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Тип статуса не найден"));

        boolean hasStatuses = !statusRepository.findByStatusTypeId(id).isEmpty();
        if (hasStatuses) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя удалить тип статуса, так как он используется в статусах");
        }

        statusTypeRepository.deleteById(id);
        logger.info("Удален тип статуса (ID: {})", id);
    }
}
