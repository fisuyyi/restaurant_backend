package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.ClientRequestDTO;
import com.company.restaurant.backend.model.*;
import com.company.restaurant.backend.repository.*;
import com.company.restaurant.backend.service.ClientRequestService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class ClientRequestServiceImpl implements ClientRequestService {

    private final ClientRequestRepository clientRequestRepository;
    private final UserRepository userRepository;
    private final StatusRepository statusRepository;
    private final RequestTypeRepository requestTypeRepository;
    private final OrderRepository orderRepository;
    private final StatusTypeRepository statusTypeRepository;

    public ClientRequestServiceImpl(ClientRequestRepository clientRequestRepository,
                                    UserRepository userRepository,
                                    StatusRepository statusRepository,
                                    RequestTypeRepository requestTypeRepository,
                                    OrderRepository orderRepository, StatusTypeRepository statusTypeRepository) {
        this.clientRequestRepository = clientRequestRepository;
        this.userRepository = userRepository;
        this.statusRepository = statusRepository;
        this.requestTypeRepository = requestTypeRepository;
        this.orderRepository = orderRepository;
        this.statusTypeRepository = statusTypeRepository;
    }

    @Override
    @Transactional
    public ClientRequestDTO create(ClientRequestDTO dto) {
        User client = userRepository.findById(dto.getClientId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Клиент не найден"));

        if (!"CLIENT".equals(client.getRole().getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Только клиент может создать обращение!");
        }
        StatusType statusType = statusTypeRepository.findByName("REQUEST")
                .orElseThrow(() -> new RuntimeException("Тип статуса 'REQUEST' не найден"));

        Status status = statusRepository.findByContentAndStatusType("Новое обращение", statusType)
                .orElseThrow(() -> new EntityNotFoundException("Статус 'Новое обращение' не найден"));

        RequestType requestType = requestTypeRepository.findById(dto.getRequestTypeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Тип обращения не найден"));

        Order order = null;
        if (dto.getOrderId() != null) {
            order = orderRepository.findById(dto.getOrderId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заказ не найден"));
            if (!order.getBooking().getClient().getId().equals(dto.getClientId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нельзя создать обращение по чужому заказу");
            }

        }
        System.out.println(">> Установлен тип обращения: " + requestType.getId() + " / " + requestType.getName());

        ClientRequest request = new ClientRequest();
        request.setClient(client);
        request.setMessage(dto.getMessage());
        request.setStatus(status);
        request.setOrder(order);
        request.setCreatedAt(LocalDateTime.now());
        request.setRequestType(requestType);
        request.setResponse(null);

        return toDto(clientRequestRepository.save(request));
    }

    @Override
    @Transactional
    public ClientRequestDTO update(Long id, ClientRequestDTO dto) {
        ClientRequest existing = clientRequestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Обращение не найдено"));

        if ("Закрыто".equalsIgnoreCase(existing.getStatus().getContent())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя редактировать закрытое обращение");
        }

        if (dto.getMessage() != null) existing.setMessage(dto.getMessage());
        if (dto.getOrderId() != null) {
            Order order = orderRepository.findById(dto.getOrderId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заказ не найден"));
            existing.setOrder(order);
        }
        if (dto.getRequestTypeId() != null) {
            RequestType type = requestTypeRepository.findById(dto.getRequestTypeId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Тип обращения не найден"));
            existing.setRequestType(type);
        }

        return toDto(clientRequestRepository.save(existing));
    }


    @Override
    @Transactional
    public void delete(Long id) {
        ClientRequest request = clientRequestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Обращение не найдено"));
        clientRequestRepository.delete(request);
    }

    @Override
    @Transactional
    public ClientRequestDTO updateStatus(Long id, Long statusId) {
        ClientRequest request = clientRequestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Обращение не найдено"));

        Status status = statusRepository.findById(statusId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Статус не найден"));

        if (!"REQUEST".equalsIgnoreCase(status.getStatusType().getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Недопустимый тип статуса");
        }


        request.setStatus(status);
        return toDto(clientRequestRepository.save(request));
    }

    @Override
    @Transactional
    public ClientRequestDTO respond(Long id, String response) {
        ClientRequest request = clientRequestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Обращение не найдено"));

        if ("Закрыто".equalsIgnoreCase(request.getStatus().getContent())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя ответить на закрытое обращение");
        }

        request.setResponse(response);
        return toDto(clientRequestRepository.save(request));
    }


    @Override
    public Page<ClientRequestDTO> getAll(int page, int size, String sortBy, String direction, String keyword) {
        Pageable pageable = PageRequest.of(page, size,
                direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy));

        Page<ClientRequest> pageResult;
        if (keyword != null && !keyword.isBlank()) {
            pageResult = clientRequestRepository.searchByKeyword(keyword.toLowerCase(), pageable);
        } else {
            pageResult = clientRequestRepository.findAll(pageable);
        }

        return pageResult.map(this::toDto);
    }

    private ClientRequestDTO toDto(ClientRequest r) {
        ClientRequestDTO dto = new ClientRequestDTO();
        dto.setId(r.getId());
        dto.setClientId(r.getClient().getId());
        dto.setClientName(r.getClient().getFirstName() + " " + r.getClient().getLastName());
        dto.setClientEmail(r.getClient().getEmail());
        dto.setClientPhone(r.getClient().getPhone());
        dto.setMessage(r.getMessage());
        dto.setResponse(r.getResponse());
        dto.setCreatedAt(r.getCreatedAt());
        dto.setOrderId(r.getOrder() != null ? r.getOrder().getId() : null);
        dto.setStatusId(r.getStatus().getId());
        dto.setStatusName(r.getStatus().getContent());
        dto.setRequestTypeId(r.getRequestType().getId());
        dto.setRequestTypeName(r.getRequestType().getName());
        return dto;
    }
}
