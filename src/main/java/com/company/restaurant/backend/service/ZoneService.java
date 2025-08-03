package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.ZoneDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ZoneService {
    ZoneDTO createZone(ZoneDTO zoneDto);
    Page<ZoneDTO> getAllZones(String name, Boolean hasTables, int page, int size, String sortBy, String direction);
    ZoneDTO getZoneById(Long id);
    ZoneDTO updateZone(Long id, ZoneDTO zoneDto);
    void deleteZone(Long id);
}
