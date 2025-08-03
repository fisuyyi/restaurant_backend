package com.company.restaurant.backend.dto.Booking;

import java.time.LocalTime;

public record TimeSlotDTO(LocalTime start, LocalTime end) {}
