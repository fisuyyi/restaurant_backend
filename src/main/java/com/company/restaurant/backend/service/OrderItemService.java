package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.Order.OrderItemDTO;

import org.springframework.data.domain.Page;
import java.util.List;
import java.util.Optional;

public interface OrderItemService {
    OrderItemDTO createOrderItem(OrderItemDTO orderItemDTO);
    List<OrderItemDTO> getAllOrderItems();
    Optional<OrderItemDTO> getOrderItemById(Long id);
    List<OrderItemDTO> getOrderItemsByOrder(Long orderId);
    void deleteOrderItem(Long id);

    Page<OrderItemDTO> getOrderItemsPaged(
            Long orderId,
            Long dishId,
            int page,
            int size,
            String sortBy,
            String direction
    );

    void decreaseQuantity(Long orderItemId, int amount);

}
