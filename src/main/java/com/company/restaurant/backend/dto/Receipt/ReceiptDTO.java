package com.company.restaurant.backend.dto.Receipt;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReceiptDTO {
    private Long id;
    private Long orderId;
    private LocalDateTime issueDate;
    private double totalAmount;
    private String paymentMethod;

    private String tableName;
    private String waiterFullName;
    private List<ReceiptItemDTO> items;
}

