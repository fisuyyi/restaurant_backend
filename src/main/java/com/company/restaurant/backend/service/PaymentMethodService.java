package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.PaymentMethodDTO;
import com.company.restaurant.backend.model.PaymentMethod;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PaymentMethodService {
    PaymentMethodDTO create(PaymentMethodDTO dto);
    PaymentMethodDTO update(Long id, PaymentMethodDTO dto);
    void delete(Long id);
    PaymentMethodDTO getById(Long id);
    List<PaymentMethodDTO> getAll();
    Page<PaymentMethodDTO> getPaged(Boolean active, String name, int page, int size, String sortBy, String direction);
    List<PaymentMethodDTO> getAllActive();

}
