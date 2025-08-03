package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.Order.OrderItemDTO;
import com.company.restaurant.backend.model.Dish;
import com.company.restaurant.backend.model.Order;
import com.company.restaurant.backend.model.OrderItem;
import com.company.restaurant.backend.repository.DishRepository;
import com.company.restaurant.backend.repository.OrderItemRepository;
import com.company.restaurant.backend.repository.OrderRepository;
import com.company.restaurant.backend.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrderItemServiceImpl implements OrderItemService {

    private static final Logger logger = LoggerFactory.getLogger(OrderItemServiceImpl.class);

    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final DishRepository dishRepository;
    private final OrderService orderService;
    private final DishService dishService;
    private final DishIngredientService dishIngredientService;
    private final CancelledIngredientService cancelledIngredientService;

    public OrderItemServiceImpl(OrderItemRepository orderItemRepository, OrderRepository orderRepository, DishRepository dishRepository, OrderService orderService, DishService dishService, DishIngredientService dishIngredientService, CancelledIngredientService cancelledIngredientService) {
        this.orderItemRepository = orderItemRepository;
        this.orderRepository = orderRepository;
        this.dishRepository = dishRepository;
        this.orderService = orderService;
        this.dishService = dishService;
        this.dishIngredientService = dishIngredientService;
        this.cancelledIngredientService = cancelledIngredientService;
    }

    @Override
    @Transactional
    public OrderItemDTO createOrderItem(OrderItemDTO orderItemDTO) {
        Order order = orderRepository.findById(orderItemDTO.orderId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Заказ не найден"));

        Dish dish = dishRepository.findById(orderItemDTO.dishId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Блюдо не найдено"));

        int quantityToAdd = orderItemDTO.quantity();

        if (!dish.isAvailable() || !dishService.isDishAvailable(dish, quantityToAdd)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Блюдо '" + dish.getName() + "' недоступно – недостаточно ингредиентов");
        }

        dishIngredientService.decreaseWarehouseByDish(dish, quantityToAdd);

        Optional<OrderItem> existingItemOpt = orderItemRepository.findByOrderId(order.getId()).stream()
                .filter(i -> i.getDish().getId().equals(dish.getId()))
                .findFirst();

        OrderItem orderItem;
        if (existingItemOpt.isPresent()) {
            orderItem = existingItemOpt.get();
            int newQuantity = orderItem.getQuantity() + quantityToAdd;
            orderItem.setQuantity(newQuantity);
            orderItem.setPrice(dish.getPrice() * newQuantity);
        } else {
            orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setDish(dish);
            orderItem.setDishName(dish.getName());
            orderItem.setQuantity(quantityToAdd);
            orderItem.setPrice(dish.getPrice() * quantityToAdd);
        }

        orderItem = orderItemRepository.save(orderItem);
        orderService.recalculateTotalAmount(orderItem.getOrder().getId());

        return convertToDto(orderItem);
    }


    @Override
    public List<OrderItemDTO> getAllOrderItems() {
        return orderItemRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<OrderItemDTO> getOrderItemById(Long id) {
        return orderItemRepository.findById(id).map(this::convertToDto);
    }

    @Override
    public List<OrderItemDTO> getOrderItemsByOrder(Long orderId) {
        return orderItemRepository.findByOrderId(orderId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }



    @Override
    public Page<OrderItemDTO> getOrderItemsPaged(Long orderId, Long dishId,
                                                 int page, int size, String sortBy, String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        PageRequest pageable = PageRequest.of(page, size, sort);

        List<OrderItem> items = orderItemRepository.findAll();

        List<OrderItemDTO> filtered = items.stream()
                .filter(item -> orderId == null || item.getOrder().getId().equals(orderId))
                .filter(item -> dishId == null || item.getDish().getId().equals(dishId))
                .map(this::convertToDto)
                .sorted((i1, i2) -> {
                    if (sortBy.equals("price")) {
                        return direction.equalsIgnoreCase("desc")
                                ? Double.compare(i2.price(), i1.price())
                                : Double.compare(i1.price(), i2.price());
                    } else if (sortBy.equals("quantity")) {
                        return direction.equalsIgnoreCase("desc")
                                ? Integer.compare(i2.quantity(), i1.quantity())
                                : Integer.compare(i1.quantity(), i2.quantity());
                    } else if (sortBy.equals("dishName")) {
                        return direction.equalsIgnoreCase("desc")
                                ? i2.dishName().compareToIgnoreCase(i1.dishName())
                                : i1.dishName().compareToIgnoreCase(i2.dishName());
                    }
                    return 0;
                })
                .toList();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        List<OrderItemDTO> pageContent = (start > end) ? List.of() : filtered.subList(start, end);

        return new PageImpl<>(pageContent, pageable, filtered.size());
    }

    @Override
    @Transactional
    public void deleteOrderItem(Long id) {
        OrderItem item = orderItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Позиция заказа не найдена"));

        Order order = item.getOrder();

        dishIngredientService.increaseWarehouseByDish(item.getDish(), item.getQuantity());

        cancelledIngredientService.logCancelledIngredientsForOrderItem(item);

        // 🗑 Удаление позиции
        orderItemRepository.delete(item);
        orderService.recalculateTotalAmount(item.getOrder().getId());
    }




    @Override
    @Transactional
    public void decreaseQuantity(Long id, int amount) {
        OrderItem item = orderItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Позиция заказа не найдена"));

        Order order = item.getOrder();
        String dishName = item.getDishName();
        Long orderId = order.getId();

        int newQuantity = item.getQuantity() - amount;

        // ⬅️ Возвращаем списанные ингредиенты
        dishIngredientService.increaseWarehouseByDish(item.getDish(), amount);

        // 📝 Лог отменённых ингредиентов
        cancelledIngredientService.logCancelledIngredientsPartial(item, amount);

        if (newQuantity > 0) {
            item.setQuantity(newQuantity);
            item.setPrice(item.getDish().getPrice() * newQuantity);
            orderItemRepository.save(item);
            orderService.recalculateTotalAmount(orderId);
        } else {
            order.getItems().remove(item);
            orderItemRepository.delete(item);
            orderService.recalculateTotalAmount(orderId);
        }
    }




    private OrderItemDTO convertToDto(OrderItem orderItem) {
        return new OrderItemDTO(
                orderItem.getId(),
                orderItem.getOrder().getId(),
                orderItem.getDish().getId(),
                orderItem.getDishName(),
                orderItem.getQuantity(),
                orderItem.getPrice()
        );
    }
}
