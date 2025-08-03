package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.Dish.DishDTO;
import com.company.restaurant.backend.model.Category;
import com.company.restaurant.backend.model.Dish;
import com.company.restaurant.backend.model.DishIngredient;
import com.company.restaurant.backend.model.Warehouse;
import com.company.restaurant.backend.repository.CategoryRepository;
import com.company.restaurant.backend.repository.DishRepository;
import com.company.restaurant.backend.repository.ReviewRepository;
import com.company.restaurant.backend.service.DishService;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DishServiceImpl implements DishService {

    private static final Logger logger = LoggerFactory.getLogger(DishServiceImpl.class);
    private static final String UPLOAD_DIR = "uploads/dishes/";

    private final DishRepository dishRepository;
    private final CategoryRepository categoryRepository;
    private final ReviewRepository reviewRepository;

    public DishServiceImpl(DishRepository dishRepository, CategoryRepository categoryRepository, ReviewRepository reviewRepository) {
        this.dishRepository = dishRepository;
        this.categoryRepository = categoryRepository;
        this.reviewRepository = reviewRepository;
    }

    @Override
    @Transactional
    public DishDTO createDish(DishDTO dishDTO) {
        Category category = categoryRepository.findById(dishDTO.categoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Категория не найдена"));

        if (dishRepository.findByNameAndCategoryId(dishDTO.name(), dishDTO.categoryId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Блюдо с таким названием уже существует в данной категории");
        }

        Dish dish = new Dish();
        dish.setName(dishDTO.name());
        dish.setDescription(dishDTO.description());
        dish.setCategory(category);
        dish.setPrice(dishDTO.price());
        dish.setAvailable(dishDTO.available());
        dish.setPhoto(null);

        dish = dishRepository.save(dish);
        logger.info("Создано блюдо: {} (Категория: {})", dish.getName(), category.getId());

        return convertToDto(dish);
    }

    @Override
    public List<DishDTO> getAllDishes() {
        return dishRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }



    @Override
    public Page<DishDTO> getDishesPaged(Long categoryId, Boolean available, int page, int size, String sortBy, String direction) {
        Pageable pageable = PageRequest.of(page, size); // без сортировки на уровне БД

        Page<Dish> dishesPage = dishRepository.findFilteredDishes(categoryId, available, pageable);

        // Конвертация и добавление среднего рейтинга
        List<DishDTO> dishDTOs = dishesPage.stream()
                .map(dish -> {
                    Double avg = reviewRepository.findAverageRatingByDishId(dish.getId());
                    return new DishDTO(
                            dish.getId(),
                            dish.getName(),
                            dish.getDescription(),
                            dish.getCategory().getId(),
                            dish.getPrice(),
                            dish.getPhoto(),
                            dish.isAvailable(),
                            avg != null ? avg : 0.0
                    );
                })
                .sorted((a, b) -> {
                    if (!"averageRating".equals(sortBy)) return 0;
                    return "desc".equalsIgnoreCase(direction)
                            ? Double.compare(b.averageRating(), a.averageRating())
                            : Double.compare(a.averageRating(), b.averageRating());
                })
                .toList();

        int start = Math.min(page * size, dishDTOs.size());
        int end = Math.min(start + size, dishDTOs.size());

        List<DishDTO> pageContent = dishDTOs.subList(start, end);

        return new PageImpl<>(pageContent, pageable, dishDTOs.size());
    }




    @Override
    public Optional<DishDTO> getDishById(Long id) {
        return dishRepository.findById(id).map(this::convertToDto);
    }

    @Override
    public List<DishDTO> getDishesByCategory(Long categoryId) {
        return dishRepository.findByCategoryId(categoryId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<DishDTO> getDishesByAvailability(boolean available) {
        return dishRepository.findByAvailable(available)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DishDTO updateDish(Long id, DishDTO dishDTO) {
        return dishRepository.findById(id)
                .map(existingDish -> {
                    // Находим категорию по ID из DTO
                    Category category = categoryRepository.findById(dishDTO.categoryId())
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Категория не найдена"));

                    existingDish.setName(dishDTO.name());
                    existingDish.setDescription(dishDTO.description());
                    existingDish.setPrice(dishDTO.price());
                    existingDish.setAvailable(dishDTO.available());
                    existingDish.setCategory(category); // 🔥 вот этого не хватало

                    dishRepository.save(existingDish);
                    logger.info("Обновлено блюдо: {}", existingDish.getName());

                    return convertToDto(existingDish);
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Блюдо не найдено"));
    }


    @Override
    @Transactional
    public void deleteDish(Long id) {
        Dish dish = dishRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Блюдо не найдено"));

        deletePhotoFile(dish.getPhoto());
        dishRepository.delete(dish);
        logger.info("Удалено блюдо: {}", dish.getName());
    }

    @Override
    @Transactional
    public String uploadDishPhoto(Long dishId, MultipartFile file) {
        Dish dish = dishRepository.findById(dishId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Блюдо не найдено"));

        if (!file.getContentType().startsWith("image/")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Файл должен быть изображением");
        }

        try {
            deletePhotoFile(dish.getPhoto());

            Files.createDirectories(Paths.get(UPLOAD_DIR));

            String filename = "dish_" + dishId + "_" + System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(UPLOAD_DIR, filename);
            Files.write(filePath, file.getBytes());

            dish.setPhoto("/uploads/dishes/" + filename);
            dishRepository.save(dish);

            logger.info("Загружено фото для блюда: {}", dish.getName());
            return dish.getPhoto();
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Ошибка загрузки фото");
        }
    }


    private void deletePhotoFile(String photoPath) {
        if (photoPath != null && !photoPath.isEmpty()) {
            try {
                Files.deleteIfExists(Paths.get(photoPath));
                logger.info("Удалено фото: {}", photoPath);
            } catch (IOException e) {
                logger.error("Ошибка удаления фото: {}", photoPath, e);
            }
        }
    }

    @Transactional
    public void updateAllDishAvailability() {
        List<Dish> dishes = dishRepository.findAll();
        for (Dish dish : dishes) {
            boolean isAvailable = isDishAvailable(dish, 1); // Проверка доступности хотя бы 1 порции
            dish.setAvailable(isAvailable);
        }
        dishRepository.saveAll(dishes);
    }

    @Override
    public boolean isDishAvailable(Dish dish, int quantity) {
        for (DishIngredient ingredient : dish.getIngredients()) {
            Warehouse stock = ingredient.getIngredient();
            double totalRequired = ingredient.getQuantity() * quantity;
            if (stock.getQuantity() < totalRequired) {
                return false;
            }
        }
        return true;
    }




    @Scheduled(fixedRate = 10000)
    @Transactional
    public void scheduledUpdateDishAvailability() {
        updateAllDishAvailability();
        logger.info("Автоматически обновлена доступность всех блюд");
    }

    private DishDTO convertToDto(Dish dish) {
        Double avgRating = reviewRepository.findAverageRatingByDishId(dish.getId());
        return new DishDTO(
                dish.getId(),
                dish.getName(),
                dish.getDescription(),
                dish.getCategory().getId(),
                dish.getPrice(),
                dish.getPhoto(),
                dish.isAvailable(),
                avgRating != null ? avgRating : 0.0
        );
    }
}
