package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.RestaurantTableDTO;
import com.company.restaurant.backend.model.RestaurantTable;
import com.company.restaurant.backend.model.Status;
import com.company.restaurant.backend.model.StatusType;
import com.company.restaurant.backend.model.Zone;
import com.company.restaurant.backend.repository.RestaurantTableRepository;
import com.company.restaurant.backend.repository.StatusRepository;
import com.company.restaurant.backend.repository.StatusTypeRepository;
import com.company.restaurant.backend.repository.ZoneRepository;
import com.company.restaurant.backend.service.RestaurantTableService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RestaurantTableServiceImpl implements RestaurantTableService {
    private static final Logger logger = LoggerFactory.getLogger(RestaurantTableServiceImpl.class);
    private static final String UPLOAD_DIR = "uploads/tables/";

    private final RestaurantTableRepository restaurantTableRepository;
    private final ZoneRepository zoneRepository;
    private final StatusRepository statusRepository;
    private final StatusTypeRepository statusTypeRepository;

    public RestaurantTableServiceImpl(RestaurantTableRepository restaurantTableRepository,
                                      ZoneRepository zoneRepository,
                                      StatusRepository statusRepository,
                                      StatusTypeRepository statusTypeRepository) {
        this.restaurantTableRepository = restaurantTableRepository;
        this.zoneRepository = zoneRepository;
        this.statusRepository = statusRepository;
        this.statusTypeRepository = statusTypeRepository;
    }

    @Override
    @Transactional
    public RestaurantTableDTO createTable(RestaurantTableDTO tableDTO) {
        Zone zone = zoneRepository.findById(tableDTO.getZoneId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Зона не найдена"));

        Status status = statusRepository.findById(tableDTO.getStatusId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Статус не найден"));

        RestaurantTable table = new RestaurantTable();
        table.setZone(zone);
        table.setTableNumber(tableDTO.getTableNumber());
        table.setSeats(tableDTO.getSeats());
        table.setStatus(status);
        table.setPhoto(null);

        table = restaurantTableRepository.save(table);
        logger.info("Создан новый столик: №{} (Зона: {}, Статус: {})", table.getTableNumber(), zone.getId(), status.getId());

        return convertToDto(table);
    }

    @Override
    public List<RestaurantTableDTO> getAllTables() {
        return restaurantTableRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<RestaurantTableDTO> getTables(Long zoneId, Long statusId, Integer minSeats, Integer maxSeats,
                                              int page, int size, String sortBy, String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        PageRequest pageable = PageRequest.of(page, size, sort);

        Page<RestaurantTable> pageResult = restaurantTableRepository.findAll(pageable);

        // 🔁 Фильтруем вручную, но только содержимое Page
        List<RestaurantTableDTO> filtered = pageResult.getContent().stream()
                .filter(table -> zoneId == null || table.getZone().getId().equals(zoneId))
                .filter(table -> statusId == null || table.getStatus().getId().equals(statusId))
                .filter(table -> minSeats == null || table.getSeats() >= minSeats)
                .filter(table -> maxSeats == null || table.getSeats() <= maxSeats)
                .map(this::convertToDto)
                .collect(Collectors.toList());

        // 🔁 Возвращаем как Page из вручную построенного списка
        return new org.springframework.data.domain.PageImpl<>(filtered, pageable, filtered.size());
    }



    @Override
    public Optional<RestaurantTableDTO> getTableById(Long id) {
        return restaurantTableRepository.findById(id).map(this::convertToDto);
    }


    @Override
    @Transactional
    public RestaurantTableDTO updateTable(Long tableId, RestaurantTableDTO tableDTO) {
        RestaurantTable table = restaurantTableRepository.findById(tableId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Столик не найден"));

        Zone zone = zoneRepository.findById(tableDTO.getZoneId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Зона не найдена"));

        StatusType statusType = statusTypeRepository.findByName("TABLES")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Тип статуса 'TABLES' не найден"));

        Status status = statusRepository.findByIdAndStatusType(tableDTO.getStatusId(), statusType)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Статус не найден или не принадлежит к 'TABLES'"));

        table.setZone(zone);
        table.setTableNumber(tableDTO.getTableNumber());
        table.setSeats(tableDTO.getSeats());
        table.setStatus(status); // 👈 теперь обновляется статус

        restaurantTableRepository.save(table);

        logger.info("Обновлен столик: №{} (Зона: {}, Мест: {}, Статус: {})",
                table.getTableNumber(), zone.getId(), table.getSeats(), status.getId());

        return convertToDto(table);
    }



    @Override
    @Transactional
    public void deleteTable(Long id) {
        RestaurantTable table = restaurantTableRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Столик не найден"));

        deletePhotoFile(table.getPhoto());
        restaurantTableRepository.delete(table);

        logger.info("Удален столик: №{}", table.getTableNumber());
    }

    @Override
    @Transactional
    public String uploadTablePhoto(Long tableId, MultipartFile file) {
        RestaurantTable table = restaurantTableRepository.findById(tableId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Столик не найден"));

        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Файл пустой");
        }

        if (!Objects.requireNonNull(file.getContentType()).startsWith("image/")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Файл должен быть изображением");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().matches(".*\\.(jpg|jpeg|png)$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Допустимые форматы: JPG, JPEG, PNG");
        }

        long maxSize = 5 * 1024 * 1024; // 5 МБ
        if (file.getSize() > maxSize) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Файл слишком большой (максимум 5 МБ)");
        }

        try {
            deletePhotoFile(table.getPhoto());

            // Создаем директорию, если её нет
            Files.createDirectories(Paths.get(UPLOAD_DIR));

            // Уникальное имя файла
            String uniqueName = "table_" + tableId + "_" + System.currentTimeMillis() + "_" + filename;
            Path filePath = Paths.get(UPLOAD_DIR, uniqueName);

            // Запись файла
            Files.write(filePath, file.getBytes());

            // Сохраняем путь в сущности
            table.setPhoto("/uploads/tables/" + uniqueName);
            restaurantTableRepository.save(table);

            logger.info("Загружено новое фото для столика №{}", table.getTableNumber());
            return table.getPhoto();

        } catch (IOException e) {
            logger.error("Ошибка при загрузке фото", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Ошибка загрузки фото");
        }
    }


    @Override
    @Transactional
    public RestaurantTableDTO updateTableStatus(Long tableId, Long statusId) {
        RestaurantTable table = restaurantTableRepository.findById(tableId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Столик не найден"));

        StatusType statusType = statusTypeRepository.findByName("TABLES")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Тип статуса 'TABLES' не найден"));

        Status status = statusRepository.findByIdAndStatusType(statusId, statusType)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Статус не найден или не принадлежит к 'TABLES'"));

        table.setStatus(status);
        restaurantTableRepository.save(table);
        logger.info("Обновлен статус столика №{} -> {}", table.getTableNumber(), status.getId());

        return convertToDto(table);
    }

    private void deletePhotoFile(String photoPath) {
        if (photoPath == null || photoPath.isEmpty()) return;

        // Получаем путь к файлу
        Path fullPath = Paths.get(UPLOAD_DIR, Paths.get(photoPath).getFileName().toString());
        try {
            Files.deleteIfExists(fullPath);
            logger.info("Фото удалено: {}", fullPath);
        } catch (IOException e) {
            logger.error("Ошибка удаления фото: {}", fullPath, e);
        }
    }

    private RestaurantTableDTO convertToDto(RestaurantTable table) {
        return new RestaurantTableDTO(
                table.getId(),
                table.getZone().getId(),
                table.getZone().getName(), // ✅ добавляем имя зоны
                table.getTableNumber(),
                table.getSeats(),
                table.getStatus().getId(),
                table.getPhoto()
        );
    }

}
