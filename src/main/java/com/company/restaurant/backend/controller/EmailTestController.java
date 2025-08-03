package com.company.restaurant.backend.controller;

import com.company.restaurant.backend.service.EmailSenderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/email")
public class EmailTestController {

    private final EmailSenderService emailSenderService;

    @PostMapping("/send")
    public ResponseEntity<String> sendTestEmail(@RequestParam String to) {
        emailSenderService.sendSimpleEmail(
                to,
                "Тестовая отправка почты",
                "Если ты читаешь это — значит всё работает! 🎉"
        );
        return ResponseEntity.ok("Письмо отправлено на " + to);
    }
}
