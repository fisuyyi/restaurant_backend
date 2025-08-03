package com.company.restaurant.backend.dto.Booking;

import java.time.LocalDateTime;

public record BookingDTO(
        Long id,
        Long clientId,
        String guestName,
        String guestPhone,
        Long tableId,
        int tableNumber,
        LocalDateTime bookingDate,
        LocalDateTime endBookingDate,
        int peopleCount,
        String status,
        Long managerId,
        String comment,
        String clientPhone,
        String clientName
) {
}
