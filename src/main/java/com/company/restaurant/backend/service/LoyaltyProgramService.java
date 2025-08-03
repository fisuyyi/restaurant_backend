package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.LoyaltyProgram.LoyaltyLevelInfoDTO;
import com.company.restaurant.backend.dto.LoyaltyProgram.LoyaltyProgramDTO;
import com.company.restaurant.backend.model.User;
import org.springframework.data.domain.Page;
import java.util.List;

public interface LoyaltyProgramService {
    LoyaltyProgramDTO create(LoyaltyProgramDTO dto);
    LoyaltyProgramDTO update(Long id, LoyaltyProgramDTO dto);
    void delete(Long id);
    LoyaltyProgramDTO getById(Long id);
    List<LoyaltyProgramDTO> getAll();
    LoyaltyLevelInfoDTO getLoyaltyLevelInfo(Long clientId);

    Page<LoyaltyProgramDTO> getProgramsPaged(Long clientId, Long levelId, Boolean active,
                                                    int page, int size, String sortBy, String direction);

    void createDefaultProgramForClient(User client);

}
