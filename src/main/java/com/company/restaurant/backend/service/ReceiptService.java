package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.Receipt.ReceiptDTO;

import java.util.Optional;

public interface ReceiptService {
    ReceiptDTO generateReceipt(Long orderId, Long paymentMethodId);
    Optional<ReceiptDTO> getByOrderId(Long orderId);
}
