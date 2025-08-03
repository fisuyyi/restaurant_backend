package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.Analytics.DailyRevenueDTO;
import com.company.restaurant.backend.dto.Order.OrderDTO;
import java.time.LocalDate;
import java.util.List;

import com.company.restaurant.backend.dto.OrderShortDTO;
import org.springframework.data.domain.Page;

public interface OrderService {
    OrderDTO createOrder(OrderDTO orderDto);
    OrderDTO getOrderById(Long orderId);
    List<OrderDTO> getAllOrders();
    List<OrderDTO> getOrdersByManager(Long managerId);
    List<OrderDTO> getOrdersByBookingDate(LocalDate date);
    List<OrderDTO> getOrdersByClient(Long clientId);
    OrderDTO updateOrderStatus(Long orderId, String newStatus, Double tips);
    OrderDTO updateOrder(Long id, OrderDTO orderDTO);
    void deleteOrder(Long orderId);
    OrderDTO payOrder(Long orderId, Long paymentMethodId);
    void recalculateTotalAmount(Long orderId);
    List<DailyRevenueDTO> getDailyRevenue(LocalDate from, LocalDate to);


    Page<OrderDTO> getOrders(Long clientId, Long managerId, Long waiterId, LocalDate bookingDate,
                                    int page, int size, String sortBy, String direction);

}
