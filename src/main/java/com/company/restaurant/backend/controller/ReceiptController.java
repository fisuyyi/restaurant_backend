package com.company.restaurant.backend.controller;
import com.company.restaurant.backend.dto.Receipt.ReceiptDTO;
import com.company.restaurant.backend.service.ReceiptService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/receipts")
@RequiredArgsConstructor
public class ReceiptController {

    private final ReceiptService receiptService;

    @PostMapping("/generate/{orderId}")
    @PreAuthorize("hasAnyRole('WAITER', 'MANAGER', 'ADMIN')")
    public ResponseEntity<ReceiptDTO> generateReceipt(
            @PathVariable Long orderId,
            @RequestParam Long paymentMethodId
    ) {
        return ResponseEntity.ok(receiptService.generateReceipt(orderId, paymentMethodId));
    }

    @GetMapping("/by-order/{orderId}")
    @PreAuthorize("hasAnyRole('WAITER', 'MANAGER', 'ADMIN')")
    public ResponseEntity<ReceiptDTO> getReceiptByOrderId(@PathVariable Long orderId) {
        return receiptService.getByOrderId(orderId)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new RuntimeException("Чек не найден"));
    }
}
