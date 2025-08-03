package com.company.restaurant.backend.controller;

import com.company.restaurant.backend.annotation.RateLimited;
import com.company.restaurant.backend.dto.AuthDataDTO.EmailChangeConfirmationRequest;
import com.company.restaurant.backend.dto.AuthDataDTO.EmailConfirmationRequest;
import com.company.restaurant.backend.dto.LoginDTO;
import com.company.restaurant.backend.dto.SignUpUserDTO;
import com.company.restaurant.backend.dto.UnconfirmedEmailChangeRequest;
import com.company.restaurant.backend.dto.UserDTO;
import com.company.restaurant.backend.exception.ResourceNotFoundException;
import com.company.restaurant.backend.model.AuthData;
import com.company.restaurant.backend.model.Role;
import com.company.restaurant.backend.model.User;
import com.company.restaurant.backend.payload.JwtResponse;
import com.company.restaurant.backend.payload.RefreshTokenRequest;
import com.company.restaurant.backend.repository.AuthDataRepository;
import com.company.restaurant.backend.repository.UserRepository;
import com.company.restaurant.backend.service.AuthHistoryService;
import com.company.restaurant.backend.service.AuthService;
import com.company.restaurant.backend.model.RefreshToken;
import com.company.restaurant.backend.security.JwtUtils;
import com.company.restaurant.backend.service.EmailSenderService;
import com.company.restaurant.backend.service.UserService;
import com.company.restaurant.backend.service.impl.RefreshTokenServiceImpl;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenServiceImpl refreshTokenService;
    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;
    private final AuthHistoryService authHistoryService;
    private final AuthDataRepository authDataRepository;
    private final UserRepository userRepository;
    private final EmailSenderService emailSenderService;


    public AuthController(AuthService authService, RefreshTokenServiceImpl refreshTokenService,
                          JwtUtils jwtUtils, PasswordEncoder passwordEncoder, UserService userService, AuthHistoryService authHistoryService, AuthDataRepository authDataRepository, UserRepository userRepository, EmailSenderService emailSenderService) {
        this.authService = authService;
        this.refreshTokenService = refreshTokenService;
        this.jwtUtils = jwtUtils;
        this.passwordEncoder = passwordEncoder;
        this.userService = userService;
        this.authHistoryService = authHistoryService;
        this.authDataRepository = authDataRepository;
        this.userRepository = userRepository;
        this.emailSenderService = emailSenderService;
    }

    @RateLimited
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody SignUpUserDTO signUpUserDTO) {
        try {
            return ResponseEntity.ok(authService.registerUser(signUpUserDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @RateLimited
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginDTO loginDTO) {
        try {
            return ResponseEntity.ok(authService.loginUser(loginDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }






    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        Optional<RefreshToken> refreshTokenOpt = refreshTokenService.findByToken(request.getRefreshToken());

        if (refreshTokenOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Недействительный Refresh Token.");
        }

        RefreshToken refreshToken = refreshTokenOpt.get();

        if (!refreshTokenService.isValid(refreshToken)) {
            refreshTokenService.deleteByUser(refreshToken.getUser());
            return ResponseEntity.badRequest().body("Срок действия Refresh Token истёк. Войдите заново.");
        }

        String newRawRefreshToken = refreshTokenService.updateRefreshToken(request.getRefreshToken());

        String newAccessToken = jwtUtils.generateToken(refreshToken.getUser().getAuthData().getLogin());

        authHistoryService.logEvent(refreshToken.getUser(), "REFRESH_TOKEN_USED");
        Role role = refreshToken.getUser().getRole();
        String roleName = role.getName();
        boolean emailConfirmed = refreshToken.getUser().getAuthData().isEmailConfirmed();
        return ResponseEntity.ok(new JwtResponse(newAccessToken, "Bearer", newRawRefreshToken, roleName, refreshToken.getUser().getId(), emailConfirmed));
    }




    @PostMapping("/logout")
    public ResponseEntity<?> logout(@Valid @RequestBody RefreshTokenRequest request) {

        Optional<RefreshToken> refreshTokenOpt = refreshTokenService.findByToken(request.getRefreshToken());

        if (refreshTokenOpt.isPresent()) {
            RefreshToken refreshToken = refreshTokenOpt.get();
            refreshTokenService.deleteByToken(request.getRefreshToken());
            authHistoryService.logEvent(refreshToken.getUser(), "LOGOUT");
            return ResponseEntity.ok("Вы успешно вышли из системы.");
        }

        return ResponseEntity.badRequest().body("Refresh Token не найден.");
    }

    @PostMapping("/logoutAll")
    public ResponseEntity<?> logoutAll(@Valid @RequestBody RefreshTokenRequest request) {

        Optional<RefreshToken> refreshTokenOpt = refreshTokenService.findByToken(request.getRefreshToken());

        if (refreshTokenOpt.isPresent()) {
            RefreshToken refreshToken = refreshTokenOpt.get();
            refreshTokenService.deleteAllExceptCurrent(request.getRefreshToken());
            authHistoryService.logEvent(refreshToken.getUser(), "LOGOUT_ALL");
            return ResponseEntity.ok("Вы успешно вышли из системы.");
        }

        return ResponseEntity.badRequest().body("Refresh Token не найден.");
    }


    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Вы не авторизованы.");
        }

        String username = authentication.getName();
        System.out.println("Запрос /me для пользователя: " + username); // Логирование для отладки

        return userService.findByLogin(username)
                .map(user -> ResponseEntity.ok(new UserDTO(
                        user.getId(),
                        user.getFirstName(),
                        user.getLastName(),
                        user.getEmail(),
                        user.getPhone(),
                        user.getBirthDate().toString()
                )))
                .orElseGet(() -> {
                    System.out.println("Пользователь не найден: " + username);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
                });
    }


    @RateLimited
    @PostMapping("/confirm-email")
    public ResponseEntity<String> confirmEmail(@RequestBody EmailConfirmationRequest request) {
        authService.confirmEmail(request);
        return ResponseEntity.ok("Email успешно подтвержден");
    }

    @PostMapping("/confirm-email-change")
    public ResponseEntity<String> confirmEmailChange(@RequestBody EmailChangeConfirmationRequest request) {
        authService.confirmEmailChange(request.getOldEmail(), request.getNewEmail(), request.getCode());
        return ResponseEntity.ok("Email успешно подтвержден");
    }


    @RateLimited
    @PostMapping("/resend-confirmation-code")
    public ResponseEntity<String> resendEmailConfirmationCode(@RequestParam String email) {
        authService.resendEmailConfirmationCode(email);
        return ResponseEntity.ok("Новый код подтверждения отправлен на почту.");
    }

    @RateLimited(limit = 3, durationInSeconds = 60) // если используешь защиту от спама
    @PostMapping("/sendConfirmationCode")
    public ResponseEntity<String> sendConfirmationCode(@RequestParam String email) {
        authService.sendEmailConfirmationCode(email);
        return ResponseEntity.ok("Код подтверждения отправлен на почту.");
    }

    @RateLimited(limit = 3, durationInSeconds = 60)
    @PostMapping("/request-email-change")
    public ResponseEntity<String> requestEmailChange(
            @RequestParam String currentEmail,
            @RequestParam String newEmail) {

        User user = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));

        userRepository.findByEmail(newEmail).ifPresent(existingUser -> {
            if (!existingUser.getId().equals(user.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Этот email уже используется");
            }
        });

        String code = String.format("%06d", new Random().nextInt(1_000_000));
        AuthData auth = user.getAuthData();
        auth.setEmailConfirmationCode(code);
        auth.setEmailCodeSentAt(LocalDateTime.now());
        auth.setEmailConfirmed(false);

        // Временно сохраняем новый email где-то (можно в поле AuthData или отдельной сущности)
        auth.setPendingNewEmail(newEmail); // добавь это поле в AuthData

        authDataRepository.save(auth);

        emailSenderService.sendSimpleEmail(
                newEmail,
                "Подтверждение нового email",
                "Ваш код для подтверждения нового email: " + code
        );

        return ResponseEntity.ok("Код отправлен на новый email.");
    }

    @RateLimited(limit = 3, durationInSeconds = 60)
    @GetMapping("/forgot-password/question")
    public ResponseEntity<?> getSecretQuestionByLogin(@RequestParam String login) {
        Optional<AuthData> authDataOpt = authDataRepository.findByLogin(login);
        if (authDataOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Пользователь с таким логином не найден");
        }

        AuthData auth = authDataOpt.get();
        if (auth.getSecretQuestion() == null) {
            return ResponseEntity.badRequest().body("Секретный вопрос не найден");
        }

        return ResponseEntity.ok(Map.of(
                "authDataId", auth.getId(),
                "question", auth.getSecretQuestion().getContent()
        ));
    }

    @RateLimited(limit = 3, durationInSeconds = 60)
    @PostMapping("/forgot-password/verify-answer")
    public ResponseEntity<?> verifySecretAnswer(
            @RequestParam Long authDataId,
            @RequestParam String answer
    ) {
        AuthData auth = authDataRepository.findById(authDataId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Учётные данные не найдены"));

        if (!passwordEncoder.matches(answer, auth.getSecretAnswer())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Неверный ответ на секретный вопрос");
        }

        return ResponseEntity.ok("Ответ верный");
    }


    @RateLimited(limit = 3, durationInSeconds = 60)
    @PutMapping("/forgot-password/reset")
    public ResponseEntity<?> resetPassword(
            @RequestParam Long authDataId,
            @RequestParam String newPassword
    ) {
        if (newPassword.length() < 6) {
            return ResponseEntity.badRequest().body("Пароль должен содержать минимум 6 символов");
        }

        AuthData auth = authDataRepository.findById(authDataId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Учётные данные не найдены"));

        auth.setPassword(passwordEncoder.encode(newPassword));
        authDataRepository.save(auth);

        return ResponseEntity.ok("Пароль успешно обновлён");
    }

    @PostMapping("/update-unconfirmed-email")
    public ResponseEntity<String> updateUnconfirmedEmail(@RequestBody UnconfirmedEmailChangeRequest request) {
        authService.updateUnconfirmedEmail(request.login(), request.newEmail());
        return ResponseEntity.ok("Email обновлён. Код подтверждения отправлен.");
    }




    @GetMapping("/secure/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("✅ Токен валиден, доступ разрешён");
    }





}
