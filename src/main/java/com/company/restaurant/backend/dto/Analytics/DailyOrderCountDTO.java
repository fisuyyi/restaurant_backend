package com.company.restaurant.backend.dto.Analytics;

import java.time.LocalDate;

public record DailyOrderCountDTO(
        LocalDate date,
        int orderCount
) {}
