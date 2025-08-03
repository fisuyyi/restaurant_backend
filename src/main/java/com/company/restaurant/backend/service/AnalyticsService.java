package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.Analytics.DailyOrderCountDTO;
import com.company.restaurant.backend.dto.Analytics.DailyRevenueDTO;

import java.time.LocalDate;
import java.util.List;

public interface AnalyticsService {
    List<DailyRevenueDTO> getDailyRevenue(LocalDate from, LocalDate to);
    List<DailyOrderCountDTO> getDailyOrderCount(LocalDate from, LocalDate to);
}
