package com.company.restaurant.backend.dto.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderDTO(
        Long id,
        Long bookingId,
        Long waiterId,
        LocalDateTime orderDateTime,
        String status,
        Long paymentMethodId,  // Теперь здесь ID, а не строка
        double totalAmount,
        Double tips,
        Integer loyaltyPoints,
        List<OrderItemDTO> items,

        String clientName,
        String clientPhone,
        String guestName,
        String guestPhone

) {}
