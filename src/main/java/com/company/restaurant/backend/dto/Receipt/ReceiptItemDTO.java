package com.company.restaurant.backend.dto.Receipt;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ReceiptItemDTO {
    private String dishName;
    private int quantity;
    private double pricePerUnit;
    private double totalPrice;
}
