package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.Dish.CategoryDTO;
import com.company.restaurant.backend.model.Category;
import com.company.restaurant.backend.repository.CategoryRepository;
import com.company.restaurant.backend.service.CategoryService;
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
public class CategoryServiceImpl implements CategoryService {

    private static final Logger logger = LoggerFactory.getLogger(CategoryServiceImpl.class);

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional
    @CacheEvict(value = {"categories", "categoryById", "categoryByName"}, allEntries = true)
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        if (categoryRepository.findByName(categoryDTO.name()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Категория с таким названием уже существует");
        }

        Category category = new Category();
        category.setName(categoryDTO.name());

        category = categoryRepository.save(category);
        logger.info("Создана категория: {}", category.getName());
        return new CategoryDTO(category.getId(), category.getName());
    }

    @Override
    @Cacheable("categories")
    public List<CategoryDTO> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(category -> new CategoryDTO(category.getId(), category.getName()))
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "categoryById", key = "#id")
    public Optional<CategoryDTO> getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .map(category -> new CategoryDTO(category.getId(), category.getName()));
    }

    @Override
    @Cacheable(value = "categoryByName", key = "#name")
    public Optional<CategoryDTO> getCategoryByName(String name) {
        return categoryRepository.findByName(name)
                .map(category -> new CategoryDTO(category.getId(), category.getName()));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"categories", "categoryById", "categoryByName"}, allEntries = true)
    public CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO) {
        return categoryRepository.findById(id)
                .map(existingCategory -> {
                    if (!existingCategory.getName().equalsIgnoreCase(categoryDTO.name()) &&
                            categoryRepository.findByName(categoryDTO.name()).isPresent()) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Категория с таким названием уже существует");
                    }

                    existingCategory.setName(categoryDTO.name());
                    categoryRepository.save(existingCategory);
                    logger.info("Обновлена категория (ID: {}): {}", existingCategory.getId(), existingCategory.getName());
                    return new CategoryDTO(existingCategory.getId(), existingCategory.getName());
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Категория не найдена"));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"categories", "categoryById", "categoryByName"}, allEntries = true)
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Категория не найдена"));

        if (!category.getDishes().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя удалить категорию, так как в ней есть блюда");
        }

        categoryRepository.deleteById(id);
        logger.info("Удалена категория (ID: {})", id);
    }
}
