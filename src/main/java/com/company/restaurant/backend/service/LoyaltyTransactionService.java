package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.LoyaltyProgram.LoyaltyTransactionDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface LoyaltyTransactionService {
    LoyaltyTransactionDTO create(LoyaltyTransactionDTO dto);
    LoyaltyTransactionDTO update(Long id, LoyaltyTransactionDTO dto);
    void delete(Long id);
    LoyaltyTransactionDTO getById(Long id);
    List<LoyaltyTransactionDTO> getAll();

    Page<LoyaltyTransactionDTO> getTransactionsPaged(
            Long clientId,
            Long orderId,
            Boolean isCredit,
            int page,
            int size,
            String sortBy,
            String direction
    );

    List<LoyaltyTransactionDTO> getByClientLogin(String login);
}
