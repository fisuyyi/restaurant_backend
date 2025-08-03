package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.RequestTypeDTO;
import com.company.restaurant.backend.exception.ResourceNotFoundException;
import com.company.restaurant.backend.model.ClientRequest;
import com.company.restaurant.backend.model.RequestType;
import com.company.restaurant.backend.repository.ClientRequestRepository;
import com.company.restaurant.backend.repository.RequestTypeRepository;
import com.company.restaurant.backend.service.RequestTypeService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RequestTypeServiceImpl implements RequestTypeService {

    private final RequestTypeRepository requestTypeRepository;
    private final ClientRequestRepository clientRequestRepository;

    @Override
    @Transactional
    public RequestTypeDTO create(RequestTypeDTO dto) {
        if (requestTypeRepository.findByNameIgnoreCase(dto.getName()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Тип обращения с таким именем уже существует");
        }

        RequestType type = new RequestType();
        type.setName(dto.getName());
        type.setActive(dto.isActive());
        return toDto(requestTypeRepository.save(type));
    }

    @Override
    @Transactional
    public RequestTypeDTO update(Long id, RequestTypeDTO dto) {
        RequestType type = requestTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Тип обращения не найден"));

        if (!type.getName().equalsIgnoreCase(dto.getName())
                && requestTypeRepository.findByNameIgnoreCase(dto.getName()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Такое имя уже используется другим типом обращения");
        }

        type.setName(dto.getName());
        type.setActive(dto.isActive());
        return toDto(requestTypeRepository.save(type));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        RequestType type = requestTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Тип обращения не найден"));

        boolean used = clientRequestRepository.existsByRequestType(type);
        if (used) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя удалить тип обращения, который уже используется в обращениях клиентов");
        }

        requestTypeRepository.delete(type);
    }

    @Override
    public RequestTypeDTO getById(Long id) {
        return requestTypeRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Тип обращения не найден"));
    }

    @Override
    public List<RequestTypeDTO> getAll() {
        return requestTypeRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<RequestTypeDTO> getPaged(Boolean active, String name, int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<RequestType> result;

        if (name != null && !name.isBlank()) {
            result = (active == null)
                    ? requestTypeRepository.findByNameContainingIgnoreCase(name, pageable)
                    : requestTypeRepository.findByActiveAndNameContainingIgnoreCase(active, name, pageable);
        } else {
            result = (active == null)
                    ? requestTypeRepository.findAll(pageable)
                    : requestTypeRepository.findByActive(active, pageable);
        }

        return result.map(this::toDto);
    }

    private RequestTypeDTO toDto(RequestType type) {
        return new RequestTypeDTO(type.getId(), type.getName(), type.isActive());
    }
}
