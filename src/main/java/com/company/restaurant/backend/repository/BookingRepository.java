package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // 🔹 Поиск бронирований по ID клиента
    List<Booking> findByClient_Id(Long clientId);

    // 🔹 Поиск бронирований по ID менеджера, который оформил бронирование
    List<Booking> findByManager_Id(Long managerId);

    // 🔹 Поиск бронирований по номеру телефона гостя (если пользователь не зарегистрирован)
    List<Booking> findByGuestPhone(String guestPhone);

    // 🔹 Поиск бронирований в указанную дату
    List<Booking> findByBookingDateBetween(LocalDateTime start, LocalDateTime end);

    // 🔹 Поиск бронирования по ID
    Optional<Booking> findById(Long id);

    boolean existsByTable_IdAndBookingDateBetween(Long tableId, LocalDateTime start, LocalDateTime end);

    List<Booking> findByClient_IdAndBookingDateBetween(Long clientId, LocalDateTime startOfDay, LocalDateTime endOfDay);

    List<Booking> findByTable_IdAndBookingDateBetween(Long tableId, LocalDateTime start, LocalDateTime end);

    @Query("""
    SELECT b FROM Booking b
    WHERE b.table.id = :tableId
      AND b.bookingDate < :endOfDay
      AND b.endBookingDate > :startOfDay
""")
    List<Booking> findOccupiedBookings(
            @Param("tableId") Long tableId,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay
    );


}
