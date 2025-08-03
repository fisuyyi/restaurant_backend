package com.company.restaurant.backend.controller;

import com.company.restaurant.backend.dto.Booking.BookingDTO;
import com.company.restaurant.backend.dto.Booking.BookingCreateDTO;
import com.company.restaurant.backend.dto.Booking.TimeSlotDTO;
import com.company.restaurant.backend.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;


    @PostMapping
    public ResponseEntity<BookingDTO> createBooking(@RequestBody BookingCreateDTO bookingCreateDTO) {
        return ResponseEntity.ok(bookingService.createBooking(bookingCreateDTO));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingDTO> getBookingById(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getBookingById(id));
    }

    @GetMapping
    public ResponseEntity<List<BookingDTO>> getAllBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<BookingDTO>> getBookingsByClient(@PathVariable Long clientId) {
        return ResponseEntity.ok(bookingService.getBookingsByClient(clientId));
    }

    @GetMapping("/manager/{managerId}")
    public ResponseEntity<List<BookingDTO>> getBookingsByManager(@PathVariable Long managerId) {
        return ResponseEntity.ok(bookingService.getBookingsByManager(managerId));
    }

    @GetMapping("/phone/{phone}")
    public ResponseEntity<List<BookingDTO>> getBookingsByPhone(@PathVariable String phone) {
        return ResponseEntity.ok(bookingService.getBookingsByPhone(phone));
    }

    @GetMapping("/date/{date}")
    public ResponseEntity<List<BookingDTO>> getBookingsByDate(@PathVariable LocalDate date) {
        return ResponseEntity.ok(bookingService.getBookingsByDate(date));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookingDTO> updateBooking(@PathVariable Long id, @RequestBody BookingCreateDTO bookingCreateDTO) {
        return ResponseEntity.ok(bookingService.updateBooking(id, bookingCreateDTO));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<BookingDTO> updateBookingStatus(@PathVariable Long id, @RequestParam String newStatus) {
        return ResponseEntity.ok(bookingService.updateBookingStatus(id, newStatus));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBooking(@PathVariable Long id) {
        bookingService.deleteBooking(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/paged")
    public ResponseEntity<Page<BookingDTO>> getBookingsPaged(
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) Long managerId,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) LocalDate date,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "bookingDate") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        return ResponseEntity.ok(bookingService.getBookingsPaged(
                clientId, managerId, phone, date, status, page, size, sortBy, direction));
    }

    @GetMapping("/occupied")
    @PreAuthorize("hasAnyRole('CLIENT', 'MANAGER', 'ADMIN')")
    public ResponseEntity<List<BookingDTO>> getOccupiedBookings(
            @RequestParam Long tableId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(bookingService.getOccupiedBookings(tableId, date));
    }



}
