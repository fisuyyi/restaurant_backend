package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.Analytics.DailyRevenueDTO;
import com.company.restaurant.backend.dto.LoyaltyProgram.LoyaltyTransactionDTO;
import com.company.restaurant.backend.dto.Order.OrderDTO;
import com.company.restaurant.backend.dto.Order.OrderItemDTO;
import com.company.restaurant.backend.model.*;
import com.company.restaurant.backend.repository.*;
import com.company.restaurant.backend.service.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final StatusRepository statusRepository;
    private final StatusTypeRepository statusTypeRepository;
    private final LoyaltyTransactionService loyaltyTransactionService;
    private final LoyaltyLevelRepository loyaltyLevelRepository;
    private final LoyaltyProgramRepository loyaltyProgramRepository;
    private final DishIngredientService dishIngredientService;
    private final CancelledIngredientService cancelledIngredientService;
    private final ReceiptService receiptService;


    @Override
    @Transactional
    public OrderDTO createOrder(OrderDTO orderDto) {
        Booking booking = bookingRepository.findById(orderDto.bookingId())
                .orElseThrow(() -> new EntityNotFoundException("Бронирование не найдено"));

        if (orderRepository.findByBooking(booking).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "К одному бронированию нельзя прикрепить более одного заказа!");
        }

        User waiter = userRepository.findById(orderDto.waiterId())
                .orElseThrow(() -> new EntityNotFoundException("Официант не найден"));



        /* LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(booking.getBookingDate()) || now.isAfter(booking.getEndBookingDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Выбранный способ оплаты недоступен!");
            throw new IllegalStateException("Заказ можно создать только в пределах времени бронирования!");
        }*/

        StatusType statusType = statusTypeRepository.findByName("ORDER")
                .orElseThrow(() -> new RuntimeException("Тип статуса 'ORDER' не найден"));

        Status status = statusRepository.findByContentAndStatusType("Обслуживается", statusType)
                .orElseThrow(() -> new EntityNotFoundException("Статус 'Обслуживается' не найден"));

        StatusType bookingStatusType = statusTypeRepository.findByName("BOOKING")
                .orElseThrow(() -> new RuntimeException("Тип статуса 'BOOKING' не найден"));

        Status inProgressStatus = statusRepository.findByContentAndStatusType("Обслуживается", bookingStatusType)
                .orElseThrow(() -> new EntityNotFoundException("Статус 'Обслуживается' не найден"));

        booking.setStatus(inProgressStatus);
        bookingRepository.save(booking);


        Order order = new Order();
        order.setBooking(booking);
        order.setWaiter(waiter);
        order.setOrderDateTime(LocalDateTime.now());
        order.setStatus(status);
        order.setPaymentMethod(null);
        order.setTotalAmount(0);
        order.setTips(0.0);
        order.setLoyaltyPoints(0);

        return convertToDto(orderRepository.save(order));
    }





    @Override
    public OrderDTO getOrderById(Long orderId) {
        Order order = orderRepository.findByIdWithItems(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Заказ не найден"));
        return convertToDto(order);
    }

    @Override
    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }


    @Override
    public Page<OrderDTO> getOrders(Long clientId, Long managerId, Long waiterId, LocalDate bookingDate,
                                    int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        PageRequest pageable = PageRequest.of(page, size, sort);

        List<Order> orders = orderRepository.findAll();

        List<OrderDTO> filtered = orders.stream()
                .filter(order -> clientId == null || (order.getBooking().getClient() != null &&
                        order.getBooking().getClient().getId().equals(clientId)))
                .filter(order -> managerId == null || (order.getBooking().getManager() != null &&
                        order.getBooking().getManager().getId().equals(managerId)))
                .filter(order -> waiterId == null || (order.getWaiter() != null &&
                        order.getWaiter().getId().equals(waiterId)))
                .filter(order -> bookingDate == null || (
                        !order.getBooking().getBookingDate().toLocalDate().isAfter(bookingDate) &&
                                !order.getBooking().getBookingDate().toLocalDate().isBefore(bookingDate)
                ))
                .map(this::convertToDto)
                .sorted((o1, o2) -> {
                    if (sortBy.equals("totalAmount")) {
                        return direction.equalsIgnoreCase("desc")
                                ? Double.compare(o2.totalAmount(), o1.totalAmount())
                                : Double.compare(o1.totalAmount(), o2.totalAmount());
                    } else if (sortBy.equals("orderDateTime")) {
                        return direction.equalsIgnoreCase("desc")
                                ? o2.orderDateTime().compareTo(o1.orderDateTime())
                                : o1.orderDateTime().compareTo(o2.orderDateTime());
                    }
                    return 0;
                })
                .toList();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());

        List<OrderDTO> pageContent = (start > end) ? List.of() : filtered.subList(start, end);

        return new PageImpl<>(pageContent, pageable, filtered.size());
    }



    @Override
    @Transactional
    public OrderDTO updateOrder(Long id, OrderDTO orderDTO) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Заказ не найден"));

        Booking newBooking = bookingRepository.findById(orderDTO.bookingId())
                .orElseThrow(() -> new EntityNotFoundException("Бронирование не найдено"));

        if (!order.getBooking().getId().equals(orderDTO.bookingId()) &&
                orderRepository.findByBooking(newBooking).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "К одному бронированию нельзя прикрепить более одного заказа!");
        }

        User waiter = userRepository.findById(orderDTO.waiterId())
                .orElseThrow(() -> new EntityNotFoundException("Официант не найден"));

        PaymentMethod paymentMethod = paymentMethodRepository.findById(orderDTO.paymentMethodId())
                .orElseThrow(() -> new EntityNotFoundException("Способ оплаты не найден"));

        // ✅ Проверка: способ оплаты должен быть активным
        if (!paymentMethod.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Выбранный способ оплаты недоступен!");
        }

        order.setBooking(newBooking);
        order.setWaiter(waiter);
        order.setPaymentMethod(paymentMethod);
        order.setTotalAmount(orderDTO.totalAmount());
        order.setTips(orderDTO.tips());
        order.setLoyaltyPoints(orderDTO.loyaltyPoints());

        return convertToDto(orderRepository.save(order));
    }




    @Override
    public List<OrderDTO> getOrdersByManager(Long managerId) {
        return orderRepository.findByBooking_Manager_Id(managerId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderDTO> getOrdersByBookingDate(LocalDate date) {
        return orderRepository.findByBooking_BookingDateBetween(date.atStartOfDay(), date.plusDays(1).atStartOfDay()).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderDTO> getOrdersByClient(Long clientId) {
        return orderRepository.findByBooking_Client_Id(clientId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderDTO updateOrderStatus(Long orderId, String newStatus, Double tips) {
        Order order = orderRepository.findByIdWithItems(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Заказ не найден"));

        String currentStatus = order.getStatus().getContent();

        if ("Отменен".equalsIgnoreCase(currentStatus) || "CHECK".equalsIgnoreCase(currentStatus)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Статус отменённого или закрытого заказа нельзя изменить");
        }

        if ("Оплачен".equalsIgnoreCase(currentStatus)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя изменить статус у уже оплаченного заказа");
        }

        StatusType statusType = statusTypeRepository.findByName("ORDER")
                .orElseThrow(() -> new RuntimeException("Тип статуса 'ORDER' не найден"));

        Status newOrderStatus = statusRepository.findByContentAndStatusType(newStatus, statusType)
                .orElseThrow(() -> new EntityNotFoundException("Статус '" + newStatus + "' не найден"));

        order.setStatus(newOrderStatus);

        Booking booking = order.getBooking();


        StatusType bookingStatusType = statusTypeRepository.findByName("BOOKING")
                .orElseThrow(() -> new RuntimeException("Тип статуса 'BOOKING' не найден"));

        if ("Оплачен".equalsIgnoreCase(newStatus)) {
            double totalAmount = order.getItems().stream()
                    .mapToDouble(OrderItem::getPrice)
                    .sum();
            order.setTotalAmount(totalAmount);

            User client = booking.getClient();

            if (tips != null) {
                order.setTips(tips);
            }

            if (client != null) {
                LoyaltyProgram program = loyaltyProgramRepository.findByClient(client)
                        .orElseThrow(() -> new EntityNotFoundException("Программа лояльности клиента не найдена"));

                LoyaltyLevel level = program.getLevel();
                double accrualRate = level.getAccrualRate();
                int calculatedPoints = (int) (totalAmount * accrualRate);

                LoyaltyTransactionDTO tx = new LoyaltyTransactionDTO();
                tx.setClientId(client.getId());
                tx.setOrderId(order.getId());
                tx.setPoints(calculatedPoints);
                tx.setCredit(true);
                tx.setDateTime(LocalDateTime.now());
                tx.setExpirationDate(LocalDate.now().plusMonths(6));
                tx.setNonExpiring(false);
                loyaltyTransactionService.create(tx);

                order.setLoyaltyPoints(calculatedPoints);
            }

            Status servedStatus = statusRepository.findByContentAndStatusType("Обслужено", bookingStatusType)
                    .orElseThrow(() -> new EntityNotFoundException("Статус 'Обслужено' не найден"));
            booking.setStatus(servedStatus);
            bookingRepository.save(booking);



        }

        if ("Отменен".equalsIgnoreCase(newStatus)) {
            Status cancelledStatus = statusRepository.findByContentAndStatusType("Отменен заказ", bookingStatusType)
                    .orElseThrow(() -> new EntityNotFoundException("Статус 'Отменен заказ' не найден"));
            booking.setStatus(cancelledStatus);
            bookingRepository.save(booking);
        }

        return convertToDto(orderRepository.save(order));
    }

    @Transactional
    public void recalculateTotalAmount(Long orderId) {
        Order order = orderRepository.findByIdWithItems(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Заказ не найден"));

        double total = order.getItems().stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();

        order.setTotalAmount(total);
        orderRepository.save(order);
    }


    @Override
    @Transactional
    public OrderDTO payOrder(Long orderId, Long paymentMethodId) {
        Order order = orderRepository.findByIdWithItems(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Заказ не найден"));

        // 1. Проверка: заказ не должен быть уже оплачен
        if ("Оплачен".equalsIgnoreCase(order.getStatus().getContent())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Заказ уже оплачен");
        }

        // 2. Найти и проверить способ оплаты
        PaymentMethod paymentMethod = paymentMethodRepository.findById(paymentMethodId)
                .orElseThrow(() -> new EntityNotFoundException("Способ оплаты не найден"));
        if (!paymentMethod.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Выбранный способ оплаты отключен");
        }

        // 3. Обновить способ оплаты
        order.setPaymentMethod(paymentMethod);

        // 4. Посчитать сумму заказа
        double totalAmount = order.getItems().stream()
                .mapToDouble(OrderItem::getPrice)
                .sum();
        order.setTotalAmount(totalAmount);

        // 5. Установить статус заказа — "Оплачен"
        StatusType statusType = statusTypeRepository.findByName("ORDER")
                .orElseThrow(() -> new RuntimeException("Тип статуса 'ORDER' не найден"));

        Status paidStatus = statusRepository.findByContentAndStatusType("Оплачен", statusType)
                .orElseThrow(() -> new EntityNotFoundException("Статус 'Оплачен' не найден"));
        order.setStatus(paidStatus);

        // 6. Обновить статус бронирования — "Обслужено"
        StatusType bookingStatusType = statusTypeRepository.findByName("BOOKING")
                .orElseThrow(() -> new RuntimeException("Тип статуса 'BOOKING' не найден"));

        Status servedStatus = statusRepository.findByContentAndStatusType("Обслужено", bookingStatusType)
                .orElseThrow(() -> new EntityNotFoundException("Статус 'Обслужено' не найден"));

        Booking booking = order.getBooking();
        booking.setStatus(servedStatus);
        bookingRepository.save(booking);

        // 7. Начислить бонусы клиенту (если есть)
        User client = booking.getClient();
        if (client != null) {
            LoyaltyProgram program = loyaltyProgramRepository.findByClient(client)
                    .orElseThrow(() -> new EntityNotFoundException("Программа лояльности не найдена"));
            LoyaltyLevel level = program.getLevel();
            int calculatedPoints = (int) (totalAmount * level.getAccrualRate());

            LoyaltyTransactionDTO tx = new LoyaltyTransactionDTO();
            tx.setClientId(client.getId());
            tx.setOrderId(order.getId());
            tx.setPoints(calculatedPoints);
            tx.setCredit(true);
            tx.setDateTime(LocalDateTime.now());
            tx.setExpirationDate(LocalDate.now().plusMonths(6));
            tx.setNonExpiring(false);
            loyaltyTransactionService.create(tx);

            order.setLoyaltyPoints(calculatedPoints);
        }

        // 8. Сохранить заказ
        Order saved = orderRepository.save(order);

        // 9. Сформировать чек
        receiptService.generateReceipt(saved.getId(), paymentMethodId);

        // 10. Вернуть DTO
        return convertToDto(saved);
    }

    @Override
    public List<DailyRevenueDTO> getDailyRevenue(LocalDate from, LocalDate to) {
        List<Order> orders = orderRepository.findByOrderDateTimeBetween(
                from.atStartOfDay(),
                to.plusDays(1).atStartOfDay()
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
    @Transactional
    public void deleteOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Заказ не найден"));
        cancelledIngredientService.logCancelledIngredients(order);
        orderRepository.delete(order);
    }

    private OrderDTO convertToDto(Order order) {
        Booking booking = order.getBooking();

        String clientName = null;
        String clientPhone = null;
        if (booking.getClient() != null) {
            clientName = booking.getClient().getFirstName() + " " + booking.getClient().getLastName();
            clientPhone = booking.getClient().getPhone();
        }

        String guestName = booking.getGuestName();
        String guestPhone = booking.getGuestPhone();

        return new OrderDTO(
                order.getId(),
                booking.getId(),
                order.getWaiter().getId(),
                order.getOrderDateTime(),
                order.getStatus().getContent(),
                order.getPaymentMethod() != null ? order.getPaymentMethod().getId() : null,
                order.getTotalAmount(),
                order.getTips(),
                order.getLoyaltyPoints(),
                order.getItems() == null ? null : order.getItems().stream()
                        .map(item -> new OrderItemDTO(
                                item.getId(),
                                item.getOrder().getId(),
                                item.getDish().getId(),
                                item.getDishName(),
                                item.getQuantity(),
                                item.getPrice()
                        ))
                        .collect(Collectors.toList()),
                clientName,
                clientPhone,
                guestName,
                guestPhone
        );
    }


}
