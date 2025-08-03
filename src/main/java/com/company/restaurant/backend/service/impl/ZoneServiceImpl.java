package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.ZoneDTO;
import com.company.restaurant.backend.model.Zone;
import com.company.restaurant.backend.repository.ZoneRepository;
import com.company.restaurant.backend.service.ZoneService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ZoneServiceImpl implements ZoneService {
    private final ZoneRepository zoneRepository;

    @Override
    @Transactional
    public ZoneDTO createZone(ZoneDTO zoneDto) {
        if (zoneRepository.existsByName(zoneDto.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Зона с таким именем уже существует!");
        }

        Zone zone = new Zone();
        zone.setName(zoneDto.getName());
        zone.setDescription(zoneDto.getDescription());

        Zone savedZone = zoneRepository.save(zone);
        return convertToDto(savedZone);
    }

    @Override
    public Page<ZoneDTO> getAllZones(String name, Boolean hasTables, int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        PageRequest pageable = PageRequest.of(page, size, sort);

        Page<Zone> zones;

        if (hasTables != null && hasTables) {
            if (name != null && !name.isBlank()) {
                zones = zoneRepository.findWithTablesByName(name, pageable);
            } else {
                zones = zoneRepository.findWithTables(pageable);
            }
        } else {
            if (name != null && !name.isBlank()) {
                zones = zoneRepository.findByNameContainingIgnoreCase(name, pageable);
            } else {
                zones = zoneRepository.findAll(pageable);
            }
        }

        return zones.map(this::convertToDto);
    }





    @Override
    public ZoneDTO getZoneById(Long id) {
        Zone zone = zoneRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Зона не найдена"));
        return convertToDto(zone);
    }

    @Override
    @Transactional
    public ZoneDTO updateZone(Long id, ZoneDTO zoneDto) {
        Zone zone = zoneRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Зона не найдена"));

        if (zoneRepository.existsByName(zoneDto.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Зона с таким именем уже существует!");
        }

        zone.setName(zoneDto.getName());
        zone.setDescription(zoneDto.getDescription());

        Zone updatedZone = zoneRepository.save(zone);
        return convertToDto(updatedZone);
    }

    @Override
    @Transactional
    public void deleteZone(Long id) {
        Zone zone = zoneRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Зона не найдена"));

        if (!zone.getTables().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя удалить зону, в которой есть столики");
        }

        zoneRepository.delete(zone);
    }


    private ZoneDTO convertToDto(Zone zone) {
        return new ZoneDTO(zone.getId(), zone.getName(), zone.getDescription());
    }
}
