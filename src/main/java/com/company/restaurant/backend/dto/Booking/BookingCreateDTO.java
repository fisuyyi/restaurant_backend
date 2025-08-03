package com.company.restaurant.backend.dto.Booking;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDateTime;

public record BookingCreateDTO(
        Long clientId,

        String guestName,

        @Pattern(regexp = "\\+?[0-9\\-\\s]{10,15}", message = "Некорректный формат телефона гостя")
        String guestPhone,
        @NotNull(message = "Столик обязателен") Long tableId,
        @NotNull(message = "Дата бронирования обязательна") LocalDateTime bookingDate,
        @NotNull(message = "Дата окончания бронирования обязательна") LocalDateTime endBookingDate,
        @Min(value = 1, message = "Количество человек должно быть не менее 1") int peopleCount,
        Long managerId,
        String comment
) {
}
