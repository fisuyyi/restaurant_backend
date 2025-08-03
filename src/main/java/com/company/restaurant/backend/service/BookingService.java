package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.Booking.BookingDTO;
import com.company.restaurant.backend.dto.Booking.BookingCreateDTO;
import com.company.restaurant.backend.dto.Booking.TimeSlotDTO;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

public interface BookingService {
    BookingDTO createBooking(BookingCreateDTO bookingCreateDTO);
    BookingDTO getBookingById(Long id);
    List<BookingDTO> getAllBookings();
    List<BookingDTO> getBookingsByClient(Long clientId);
    List<BookingDTO> getBookingsByManager(Long managerId);
    List<BookingDTO> getBookingsByPhone(String phone);
    List<BookingDTO> getBookingsByDate(LocalDate date);
    BookingDTO updateBooking(Long id, BookingCreateDTO bookingCreateDTO);
    void deleteBooking(Long id);
    BookingDTO updateBookingStatus(Long id, String newStatus);
    List<BookingDTO> getOccupiedBookings(Long tableId, LocalDate date);



    Page<BookingDTO> getBookingsPaged(
            Long clientId,
            Long managerId,
            String phone,
            LocalDate date,
            String status,
            int page,
            int size,
            String sortBy,
            String direction
    );

}
