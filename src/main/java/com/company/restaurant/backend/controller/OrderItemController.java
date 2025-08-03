package com.company.restaurant.backend.controller;

import com.company.restaurant.backend.dto.Order.OrderItemDTO;
import com.company.restaurant.backend.service.OrderItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/order-items")
@RequiredArgsConstructor
public class OrderItemController {

    private final OrderItemService orderItemService;

    @PostMapping
    @PreAuthorize("hasRole('WAITER')")
    public ResponseEntity<OrderItemDTO> createOrderItem(@RequestBody OrderItemDTO orderItemDTO) {
        return ResponseEntity.ok(orderItemService.createOrderItem(orderItemDTO));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('WAITER', 'MANAGER', 'ADMIN')")
    public ResponseEntity<List<OrderItemDTO>> getAllOrderItems() {
        return ResponseEntity.ok(orderItemService.getAllOrderItems());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('WAITER', 'MANAGER', 'ADMIN')")
    public ResponseEntity<OrderItemDTO> getOrderItemById(@PathVariable Long id) {
        return orderItemService.getOrderItemById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('WAITER')")
    public ResponseEntity<Void> deleteOrderItem(@PathVariable Long id) {
        orderItemService.deleteOrderItem(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/paged")
    @PreAuthorize("hasAnyRole('WAITER', 'MANAGER', 'ADMIN')")
    public ResponseEntity<Page<OrderItemDTO>> getOrderItemsPaged(
            @RequestParam(required = false) Long orderId,
            @RequestParam(required = false) Long dishId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        return ResponseEntity.ok(orderItemService.getOrderItemsPaged(
                orderId, dishId, page, size, sortBy, direction
        ));
    }

    @PatchMapping("/decrease/{id}")
    @PreAuthorize("hasRole('WAITER')")
    public ResponseEntity<Void> decreaseQuantity(
            @PathVariable Long id,
            @RequestParam int amount
    ) {
        orderItemService.decreaseQuantity(id, amount);
        return ResponseEntity.noContent().build();
    }
}
