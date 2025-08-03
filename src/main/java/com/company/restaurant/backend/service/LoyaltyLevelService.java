package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.LoyaltyProgram.LoyaltyLevelDTO;
import com.company.restaurant.backend.model.User;

import java.util.List;

public interface LoyaltyLevelService {
    LoyaltyLevelDTO create(LoyaltyLevelDTO dto);
    LoyaltyLevelDTO update(Long id, LoyaltyLevelDTO dto);
    void delete(Long id);
    LoyaltyLevelDTO getById(Long id);
    List<LoyaltyLevelDTO> getAll();
    void updateClientLevelIfNeeded(User client);

}
