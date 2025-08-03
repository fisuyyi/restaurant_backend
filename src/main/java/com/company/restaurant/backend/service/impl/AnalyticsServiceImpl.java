package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.Analytics.DailyOrderCountDTO;
import com.company.restaurant.backend.dto.Analytics.DailyRevenueDTO;
import com.company.restaurant.backend.model.Order;
import com.company.restaurant.backend.repository.OrderRepository;
import com.company.restaurant.backend.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final OrderRepository orderRepository;

    @Override
    public List<DailyRevenueDTO> getDailyRevenue(LocalDate from, LocalDate to) {
        List<Order> orders = orderRepository.findByOrderDateTimeBetween(
                from.atStartOfDay(), to.plusDays(1).atStartOfDay()
        );

        return orders.stream()
                .filter(o -> "Оплачен".equalsIgnoreCase(o.getStatus().getContent()))
                .collect(Collectors.groupingBy(
                        o -> o.getOrderDateTime().toLocalDate(),
                        Collectors.summingDouble(Order::getTotalAmount)
                ))
                .entrySet().stream()
                .map(e -> new DailyRevenueDTO(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(DailyRevenueDTO::date))
                .toList();
    }

    @Override
    public List<DailyOrderCountDTO> getDailyOrderCount(LocalDate from, LocalDate to) {
        List<Order> orders = orderRepository.findByOrderDateTimeBetween(
                from.atStartOfDay(),
                to.plusDays(1).atStartOfDay()
        );

        return orders.stream()
                .collect(Collectors.groupingBy(
                        o -> o.getOrderDateTime().toLocalDate(),
                        Collectors.reducing(0, e -> 1, Integer::sum)
                ))
                .entrySet().stream()
                .map(e -> new DailyOrderCountDTO(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(DailyOrderCountDTO::date))
                .toList();
    }

}

