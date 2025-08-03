package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.LoyaltyProgram.LoyaltyLevelDTO;
import com.company.restaurant.backend.exception.ResourceNotFoundException;
import com.company.restaurant.backend.model.LoyaltyLevel;
import com.company.restaurant.backend.model.LoyaltyProgram;
import com.company.restaurant.backend.model.User;
import com.company.restaurant.backend.repository.LoyaltyLevelRepository;
import com.company.restaurant.backend.repository.LoyaltyProgramRepository;
import com.company.restaurant.backend.service.LoyaltyLevelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LoyaltyLevelServiceImpl implements LoyaltyLevelService {

    private final LoyaltyLevelRepository loyaltyLevelRepository;
    private final LoyaltyProgramRepository loyaltyProgramRepository;



    @Override
    public LoyaltyLevelDTO create(LoyaltyLevelDTO dto) {
        if (loyaltyLevelRepository.existsByName(dto.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Уровень с таким названием уже существует");
        }

        LoyaltyLevel level = new LoyaltyLevel();
        level.setName(dto.getName());
        level.setMinPoints(dto.getMinPoints());
        level.setAccrualRate(dto.getAccrualRate());

        return toDto(loyaltyLevelRepository.save(level));
    }

    @Override
    public LoyaltyLevelDTO update(Long id, LoyaltyLevelDTO dto) {
        LoyaltyLevel level = loyaltyLevelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Уровень не найден"));

        if (!level.getName().equals(dto.getName()) && loyaltyLevelRepository.existsByName(dto.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Уровень с таким названием уже существует");
        }

        level.setName(dto.getName());
        level.setMinPoints(dto.getMinPoints());
        level.setAccrualRate(dto.getAccrualRate());

        return toDto(loyaltyLevelRepository.save(level));
    }

    @Override
    public void delete(Long id) {
        LoyaltyLevel level = loyaltyLevelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Уровень не найден"));

        boolean isUsed = loyaltyProgramRepository.existsByLevel(level);
        if (isUsed) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя удалить уровень, так как он используется в программе лояльности.");
        }

        loyaltyLevelRepository.delete(level);
    }


    @Override
    public LoyaltyLevelDTO getById(Long id) {
        LoyaltyLevel level = loyaltyLevelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Уровень не найден"));

        return toDto(level);
    }

    @Override
    public List<LoyaltyLevelDTO> getAll() {
        return loyaltyLevelRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public void updateClientLevelIfNeeded(User client) {
        LoyaltyProgram program = loyaltyProgramRepository.findByClient(client)
                .orElseThrow(() -> new ResourceNotFoundException("У клиента нет программы лояльности"));

        int currentPoints = program.getPoints();
        LoyaltyLevel currentLevel = program.getLevel();

        // Найдём самый высокий доступный уровень
        List<LoyaltyLevel> allLevels = loyaltyLevelRepository.findAll();

        LoyaltyLevel bestAvailable = allLevels.stream()
                .filter(level -> currentPoints >= level.getMinPoints())
                .max((l1, l2) -> Integer.compare(l1.getMinPoints(), l2.getMinPoints()))
                .orElse(currentLevel); // safety fallback

        // Обновим уровень, если изменился
        if (!bestAvailable.equals(currentLevel)) {
            program.setLevel(bestAvailable);
            loyaltyProgramRepository.save(program);
        }
    }

    private LoyaltyLevelDTO toDto(LoyaltyLevel level) {
        LoyaltyLevelDTO dto = new LoyaltyLevelDTO();
        dto.setId(level.getId());
        dto.setName(level.getName());
        dto.setMinPoints(level.getMinPoints());
        dto.setAccrualRate(level.getAccrualRate());
        return dto;
    }
}
