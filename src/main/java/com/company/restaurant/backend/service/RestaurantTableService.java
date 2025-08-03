package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.RestaurantTableDTO;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Page;
import java.util.List;
import java.util.Optional;

public interface RestaurantTableService {
    RestaurantTableDTO createTable(RestaurantTableDTO tableDTO);
    List<RestaurantTableDTO> getAllTables();
    Optional<RestaurantTableDTO> getTableById(Long id);
    void deleteTable(Long id);
    String uploadTablePhoto(Long tableId, MultipartFile file);
    RestaurantTableDTO updateTableStatus(Long tableId, Long statusId);
    RestaurantTableDTO updateTable(Long tableId, RestaurantTableDTO tableDTO);

    Page<RestaurantTableDTO> getTables(
            Long zoneId,
            Long statusId,
            Integer minSeats,
            Integer maxSeats,
            int page,
            int size,
            String sortBy,
            String direction
    );

}
