package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.ClientRequestDTO;
import org.springframework.data.domain.Page;

public interface ClientRequestService {
    ClientRequestDTO create(ClientRequestDTO dto);
    ClientRequestDTO update(Long id, ClientRequestDTO dto);
    void delete(Long id);
    ClientRequestDTO updateStatus(Long id, Long statusId);
    ClientRequestDTO respond(Long id, String response); // ответ от менеджера
    Page<ClientRequestDTO> getAll(int page, int size, String sortBy, String direction, String keyword);
}
