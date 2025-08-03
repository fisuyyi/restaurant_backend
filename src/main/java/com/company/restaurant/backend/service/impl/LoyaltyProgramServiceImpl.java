package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.LoyaltyProgram.LoyaltyLevelInfoDTO;
import com.company.restaurant.backend.dto.LoyaltyProgram.LoyaltyProgramDTO;
import com.company.restaurant.backend.exception.ResourceNotFoundException;
import com.company.restaurant.backend.model.LoyaltyLevel;
import com.company.restaurant.backend.model.LoyaltyProgram;
import com.company.restaurant.backend.model.User;
import com.company.restaurant.backend.repository.LoyaltyLevelRepository;
import com.company.restaurant.backend.repository.LoyaltyProgramRepository;
import com.company.restaurant.backend.repository.UserRepository;
import com.company.restaurant.backend.service.LoyaltyProgramService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.server.ResponseStatusException;


import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LoyaltyProgramServiceImpl implements LoyaltyProgramService {

    private final LoyaltyProgramRepository loyaltyProgramRepository;
    private final UserRepository userRepository;
    private final LoyaltyLevelRepository loyaltyLevelRepository;

    @Override
    public LoyaltyProgramDTO create(LoyaltyProgramDTO dto) {
        User client = userRepository.findById(dto.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Клиент не найден"));

        if (loyaltyProgramRepository.existsByClient(client)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "У клиента уже есть программа лояльности");
        }

        LoyaltyLevel level = loyaltyLevelRepository.findById(dto.getLevelId())
                .orElseThrow(() -> new ResourceNotFoundException("Уровень не найден"));

        LoyaltyProgram program = new LoyaltyProgram();
        program.setClient(client);
        program.setPoints(dto.getPoints());
        program.setLevel(level);

        return toDto(loyaltyProgramRepository.save(program));
    }

    @Transactional
    @Override
    public LoyaltyProgramDTO update(Long id, LoyaltyProgramDTO dto) {
        LoyaltyProgram program = loyaltyProgramRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Программа не найдена"));

        if (!program.getClient().getId().equals(dto.getClientId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя изменить клиента для программы лояльности");
        }

        LoyaltyLevel level = loyaltyLevelRepository.findById(dto.getLevelId())
                .orElseThrow(() -> new ResourceNotFoundException("Уровень не найден"));

        program.setPoints(dto.getPoints());
        program.setLevel(level);
        System.out.println(dto.isActive());
        program.setActive(dto.isActive());

        System.out.println("Перед сохранением в сущности: " + program.isActive());
        return toDto(loyaltyProgramRepository.save(program));
    }



    @Override
    @Transactional
    public void delete(Long id) {
        LoyaltyProgram program = loyaltyProgramRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Программа не найдена"));
        User client = program.getClient();
        client.setLoyaltyProgram(null); // важно: нужно для Hibernate

        loyaltyProgramRepository.delete(program);
    }



    @Override
    public LoyaltyProgramDTO getById(Long id) {
        return loyaltyProgramRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Программа не найдена"));
    }


    @Override
    public Page<LoyaltyProgramDTO> getProgramsPaged(Long clientId, Long levelId, Boolean active,
                                                    int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        PageRequest pageable = PageRequest.of(page, size, sort);

        List<LoyaltyProgram> all = loyaltyProgramRepository.findAll();

        List<LoyaltyProgramDTO> filtered = all.stream()
                .filter(p -> clientId == null || p.getClient().getId().equals(clientId))
                .filter(p -> levelId == null || p.getLevel().getId().equals(levelId))
                .filter(p -> active == null || p.isActive() == active) // 👈 Фильтрация по активности
                .map(this::toDto)
                .sorted((p1, p2) -> {
                    if (sortBy.equals("points")) {
                        return direction.equalsIgnoreCase("desc")
                                ? Integer.compare(p2.getPoints(), p1.getPoints())
                                : Integer.compare(p1.getPoints(), p2.getPoints());
                    } else if (sortBy.equals("levelName")) {
                        String l1 = loyaltyLevelRepository.findById(p1.getLevelId()).map(LoyaltyLevel::getName).orElse("");
                        String l2 = loyaltyLevelRepository.findById(p2.getLevelId()).map(LoyaltyLevel::getName).orElse("");
                        return direction.equalsIgnoreCase("desc")
                                ? l2.compareToIgnoreCase(l1)
                                : l1.compareToIgnoreCase(l2);
                    }
                    return 0;
                })
                .toList();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        List<LoyaltyProgramDTO> content = (start > end) ? List.of() : filtered.subList(start, end);

        return new PageImpl<>(content, pageable, filtered.size());
    }



    @Transactional
    @Override
    public LoyaltyLevelInfoDTO getLoyaltyLevelInfo(Long clientId) {
        LoyaltyProgram program = loyaltyProgramRepository.findByClientId(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Программа не найдена"));
        LoyaltyLevel currentLevel = program.getLevel();
        int currentPoints = program.getPoints();

        LoyaltyLevel nextLevel = loyaltyLevelRepository.findAll().stream()
                .filter(level -> level.getMinPoints() > currentPoints).min(Comparator.comparingInt(LoyaltyLevel::getMinPoints))
                .orElse(null);

        int pointsToNext = nextLevel != null ? nextLevel.getMinPoints() - currentPoints : 0;

        return new LoyaltyLevelInfoDTO(currentLevel.getName(), currentPoints,
                nextLevel != null ? nextLevel.getName() : null,
                pointsToNext);
    }


    @Override
    public List<LoyaltyProgramDTO> getAll() {
        return loyaltyProgramRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }


    @Override
    public void createDefaultProgramForClient(User client) {
        LoyaltyProgram loyaltyProgram = new LoyaltyProgram();
        loyaltyProgram.setClient(client);
        loyaltyProgram.setPoints(0);
        loyaltyProgram.setActive(false); // 👈 изначально неактивна

        LoyaltyLevel defaultLevel = loyaltyLevelRepository.findByName("Bronze")
                .orElseThrow(() -> new EntityNotFoundException("Базовый уровень не найден"));

        loyaltyProgram.setLevel(defaultLevel);

        loyaltyProgramRepository.save(loyaltyProgram);
    }




    private LoyaltyProgramDTO toDto(LoyaltyProgram program) {
        LoyaltyProgramDTO dto = new LoyaltyProgramDTO();
        dto.setId(program.getId());
        dto.setClientId(program.getClient().getId());
        dto.setPoints(program.getPoints());
        dto.setLevelId(program.getLevel().getId());

        User client = program.getClient();
        dto.setClientName(client.getFirstName() + " " + client.getLastName());
        dto.setClientPhone(client.getPhone());
        dto.setClientEmail(client.getEmail());

        LoyaltyLevel level = program.getLevel();
        dto.setLevelName(level.getName());
        dto.setActive(program.isActive());

        return dto;
    }
}
