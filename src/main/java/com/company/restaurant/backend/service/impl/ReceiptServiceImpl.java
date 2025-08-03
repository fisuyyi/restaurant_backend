package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.Receipt.ReceiptDTO;
import com.company.restaurant.backend.dto.Receipt.ReceiptItemDTO;
import com.company.restaurant.backend.model.Order;
import com.company.restaurant.backend.model.OrderItem;
import com.company.restaurant.backend.model.PaymentMethod;
import com.company.restaurant.backend.model.Receipt;
import com.company.restaurant.backend.repository.OrderRepository;
import com.company.restaurant.backend.repository.PaymentMethodRepository;
import com.company.restaurant.backend.repository.ReceiptRepository;
import com.company.restaurant.backend.service.ReceiptService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReceiptServiceImpl implements ReceiptService {

    private final ReceiptRepository receiptRepository;
    private final OrderRepository orderRepository;
    private final PaymentMethodRepository paymentMethodRepository;

    @Override
    public ReceiptDTO generateReceipt(Long orderId, Long paymentMethodId) {
        if (receiptRepository.findByOrderId(orderId).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Чек уже сформирован для этого заказа");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заказ не найден"));

        // Проверка статуса заказа



        PaymentMethod paymentMethod = paymentMethodRepository.findById(paymentMethodId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Способ оплаты не найден"));

        double total = order.getItems().stream()
                .mapToDouble(item -> roundToTwoDecimals(item.getDish().getPrice() * item.getQuantity()))
                .sum();

        Receipt receipt = new Receipt();
        receipt.setOrder(order);
        receipt.setIssueDate(LocalDateTime.now());
        receipt.setTotalAmount(total);
        receipt.setPaymentMethod(paymentMethod);

        receipt = receiptRepository.save(receipt);

        return toDTO(receipt);
    }

    @Override
    public Optional<ReceiptDTO> getByOrderId(Long orderId) {
        return receiptRepository.findByOrderId(orderId).map(this::toDTO);
    }

    private ReceiptDTO toDTO(Receipt receipt) {
        Order order = receipt.getOrder();

        String tableName = "Столик №" + order.getBooking().getTable().getTableNumber();
        if (order.getBooking().getTable().getZone() != null) {
            tableName += " (" + order.getBooking().getTable().getZone().getName() + ")";
        }

        String waiterName = order.getWaiter() != null
                ? order.getWaiter().getLastName() + " " +
                order.getWaiter().getFirstName().charAt(0) + "." +
                (order.getWaiter().getMiddleName() != null ? order.getWaiter().getMiddleName().charAt(0) + "." : "")
                : "—";

        List<ReceiptItemDTO> items = order.getItems().stream().map(item -> {
            ReceiptItemDTO dto = new ReceiptItemDTO();
            dto.setDishName(item.getDish().getName());
            dto.setQuantity(item.getQuantity());
            dto.setPricePerUnit(roundToTwoDecimals(item.getDish().getPrice()));
            dto.setTotalPrice(roundToTwoDecimals(item.getDish().getPrice() * item.getQuantity()));
            return dto;
        }).toList();

        ReceiptDTO dto = new ReceiptDTO();
        dto.setId(receipt.getId());
        dto.setOrderId(order.getId());
        dto.setIssueDate(receipt.getIssueDate());
        dto.setTotalAmount(roundToTwoDecimals(receipt.getTotalAmount()));
        dto.setPaymentMethod(receipt.getPaymentMethod().getName());
        dto.setTableName(tableName);
        dto.setWaiterFullName(waiterName);
        dto.setItems(items);

        return dto;
    }

    private double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
