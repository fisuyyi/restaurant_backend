package com.company.restaurant.backend.dto.Analytics;

import java.time.LocalDate;


public record DailyRevenueDTO(LocalDate date, double totalRevenue) {}
