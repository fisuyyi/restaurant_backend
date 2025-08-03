package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.AuthDataDTO.EmailConfirmationRequest;
import com.company.restaurant.backend.dto.LoginDTO;
import com.company.restaurant.backend.dto.SignUpUserDTO;
import com.company.restaurant.backend.exception.ResourceNotFoundException;
import com.company.restaurant.backend.model.*;
import com.company.restaurant.backend.payload.JwtResponse;
import com.company.restaurant.backend.repository.*;
import com.company.restaurant.backend.security.JwtUtils;
import com.company.restaurant.backend.service.AuthService;
import com.company.restaurant.backend.service.AuthHistoryService;
import com.company.restaurant.backend.service.EmailSenderService;
import com.company.restaurant.backend.service.LoyaltyProgramService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.Random;

@Service
public class AuthServiceImpl implements AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserRepository userRepository;
    private final AuthDataRepository authDataRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecretQuestionRepository secretQuestionRepository;
    private final JwtUtils jwtUtils;
    private final RefreshTokenServiceImpl refreshTokenService;
    private final AuthHistoryService authHistoryService;
    private final EmailSenderService emailSenderService;
    private final LoyaltyProgramService loyaltyProgramService;
    private final LoyaltyProgramRepository loyaltyProgramRepository;

    public AuthServiceImpl(UserRepository userRepository, AuthDataRepository authDataRepository,
                           RoleRepository roleRepository, PasswordEncoder passwordEncoder,
                           SecretQuestionRepository secretQuestionRepository, JwtUtils jwtUtils,
                           RefreshTokenServiceImpl refreshTokenService, AuthHistoryService authHistoryService, EmailSenderService emailSenderService, LoyaltyProgramService loyaltyProgramService, LoyaltyProgramRepository loyaltyProgramRepository) {
        this.userRepository = userRepository;
        this.authDataRepository = authDataRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.secretQuestionRepository = secretQuestionRepository;
        this.jwtUtils = jwtUtils;
        this.refreshTokenService = refreshTokenService;
        this.authHistoryService = authHistoryService;
        this.emailSenderService = emailSenderService;
        this.loyaltyProgramService = loyaltyProgramService;
        this.loyaltyProgramRepository = loyaltyProgramRepository;
    }

    @Override
    public JwtResponse registerUser(SignUpUserDTO signUpUserDTO) {
        if (authDataRepository.findByLogin(signUpUserDTO.getLogin()).isPresent()) {
            logger.warn("Регистрация с уже занятым логином: {}", signUpUserDTO.getLogin());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Логин уже используется!");
        }

        if (userRepository.findByEmail(signUpUserDTO.getEmail()).isPresent()) {
            logger.warn("Регистрация с уже занятым email: {}", signUpUserDTO.getEmail());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,  "Email уже используется!");
        }

        if (userRepository.findByPhone(signUpUserDTO.getPhone()).isPresent()) {
            logger.warn("Регистрация с уже занятым номером телефона: {}", signUpUserDTO.getPhone());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Введенный номер телефона уже занят!");
        }

        String login = signUpUserDTO.getLogin();

        if (!login.matches("^[a-zA-Z][a-zA-Z0-9]{5,}$")){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Логин должен содержать только латинские буквы и быть длиной не менее 6 символов"
            );
        }




        if (Period.between(signUpUserDTO.getBirthDate(), LocalDate.now()).getYears() < 18) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Регистрация доступна только лицам старше 18 лет");
        }


        SecretQuestion secretQuestion = secretQuestionRepository.findById(signUpUserDTO.getSecretQuestionId())
                .orElseThrow(() -> {
                    logger.error("Ошибка: Секретный вопрос с ID {} не найден", signUpUserDTO.getSecretQuestionId());
                    return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Секретный вопрос не найден");
                });

        Role userRole = roleRepository.findByName("CLIENT")
                .orElseThrow(() -> {
                    logger.error("Ошибка: Роль CLIENT не найдена");
                    return new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Роль USER не найдена!");
                });

        User user = new User();
        user.setFirstName(signUpUserDTO.getFirstName());
        user.setLastName(signUpUserDTO.getLastName());
        user.setMiddleName(signUpUserDTO.getMiddleName());
        user.setPhone(signUpUserDTO.getPhone());
        user.setEmail(signUpUserDTO.getEmail());
        user.setBirthDate(signUpUserDTO.getBirthDate());
        user.setActive(true);
        user.setRole(userRole);

        User savedUser = userRepository.save(user);

        AuthData authData = new AuthData();
        authData.setLogin(signUpUserDTO.getLogin());
        authData.setPassword(passwordEncoder.encode(signUpUserDTO.getPassword()));
        authData.setSecretAnswer(passwordEncoder.encode(signUpUserDTO.getSecretAnswer()));
        authData.setSecretQuestion(secretQuestion);
        authData.setUser(savedUser);
        authData.setEmailConfirmed(false);

        savedUser.setAuthData(authData);


        authDataRepository.save(authData);
        userRepository.save(savedUser);

        sendEmailConfirmationCode(signUpUserDTO.getEmail());
        loyaltyProgramService.createDefaultProgramForClient(savedUser);



        String token = jwtUtils.generateToken(authData.getLogin());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(savedUser);

        logger.info("Успешная регистрация: {}", savedUser.getEmail());

        authHistoryService.logEvent(savedUser, "REGISTER");
        Role role = savedUser.getRole();
        String roleName = role.getName();

        boolean emailConfirmed = authData.isEmailConfirmed();
        return new JwtResponse(token, "Bearer", refreshToken.getToken(), roleName, savedUser.getId(), emailConfirmed);
    }

    @Override
    public JwtResponse loginUser(LoginDTO loginDTO) {
        AuthData authData = authDataRepository.findByLogin(loginDTO.getLogin())
                .orElseThrow(() -> {
                    logger.warn("Попытка входа с несуществующим логином: {}", loginDTO.getLogin());
                    return new ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED, "Неверный логин или пароль");
                });

        if (!authData.getUser().isActive()) {
            logger.warn("Попытка входа заблокированного пользователя: {}", loginDTO.getLogin());
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Аккаунт заблокирован! Обратитесь к администратору."
            );
        }


        if (!passwordEncoder.matches(loginDTO.getPassword(), authData.getPassword())) {
            logger.warn("Неудачная попытка входа: {}", loginDTO.getLogin());
            throw new ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED, "Неверный логин или пароль");
        }

        refreshTokenService.enforceTokenLimit(authData.getUser());

        RefreshToken refreshToken = refreshTokenService.createRefreshToken(authData.getUser());
        String token = jwtUtils.generateToken(authData.getLogin());

        logger.info("Успешный вход: {}", loginDTO.getLogin());

        authHistoryService.logEvent(authData.getUser(), "LOGIN");
        User user = authData.getUser();
        Role role = user.getRole();
        String roleName = role.getName();
        boolean emailConfirmed = authData.isEmailConfirmed();
        return new JwtResponse(token, "Bearer", refreshToken.getToken(), roleName, user.getId(), emailConfirmed);
    }



    @Override
    public void sendEmailConfirmationCode(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));

        AuthData auth = user.getAuthData();

        String code = String.format("%06d", new Random().nextInt(1_000_000));
        auth.setEmailConfirmationCode(code);
        auth.setEmailCodeSentAt(LocalDateTime.now());
        auth.setEmailConfirmed(false);

        authDataRepository.save(auth);

        emailSenderService.sendSimpleEmail(
                email,
                "Код подтверждения электронной почты",
                "Ваш код подтверждения: " + code
        );
    }

    @Override
    public void updateUnconfirmedEmail(String login, String newEmail) {
        AuthData authData = authDataRepository.findByLogin(login)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));

        if (authData.isEmailConfirmed()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email уже подтверждён");
        }

        userRepository.findByEmail(newEmail).ifPresent(existing -> {
            if (!existing.getId().equals(authData.getUser().getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Этот email уже используется");
            }
        });

        String code = String.format("%06d", new Random().nextInt(1_000_000));

        User user = authData.getUser();
        user.setEmail(newEmail);

        authData.setEmailConfirmed(false);
        authData.setEmailConfirmationCode(code);
        authData.setEmailCodeSentAt(LocalDateTime.now());

        userRepository.save(user);
        authDataRepository.save(authData);

        emailSenderService.sendSimpleEmail(
                newEmail,
                "Код подтверждения электронной почты",
                "Ваш код подтверждения: " + code
        );
    }


    @Override
    public void resendEmailConfirmationCode(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));

        AuthData auth = user.getAuthData();

        if (auth.isEmailConfirmed()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email уже подтвержден");
        }

        if (auth.getEmailCodeSentAt() != null &&
                auth.getEmailCodeSentAt().isAfter(LocalDateTime.now().minusMinutes(1))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Вы уже запрашивали код недавно. Повторите позже.");
        }

        String code = String.format("%06d", new Random().nextInt(1_000_000));
        auth.setEmailConfirmationCode(code);
        auth.setEmailCodeSentAt(LocalDateTime.now());

        authDataRepository.save(auth);

        emailSenderService.sendSimpleEmail(
                email,
                "Новый код подтверждения",
                "Ваш новый код подтверждения: " + code
        );
    }

    @Override
    public void confirmEmailChange(String oldEmail, String newEmail, String code) {
        User user = userRepository.findByEmail(oldEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));

        AuthData auth = user.getAuthData();

        if (auth.isEmailConfirmed()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email уже подтвержден");
        }

        if (!code.equals(auth.getEmailConfirmationCode())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Неверный код");
        }

        if (auth.getEmailCodeSentAt() == null || auth.getEmailCodeSentAt().isBefore(LocalDateTime.now().minusMinutes(10))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Код истёк");
        }

        user.setEmail(newEmail);
        auth.setEmailConfirmed(true);
        auth.setEmailConfirmationCode(null);
        auth.setEmailCodeSentAt(null);

        userRepository.save(user);
        authDataRepository.save(auth);
    }

    @Override
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String login = authentication.getName();
        return authDataRepository.findByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"))
                .getUser();
    }




    public void confirmEmail(EmailConfirmationRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));

        AuthData auth = user.getAuthData();

        if (auth.isEmailConfirmed()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email уже подтвержден");
        }

        if (auth.getEmailConfirmationCode() == null ||
                !auth.getEmailConfirmationCode().equals(request.code())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Неверный код подтверждения");
        }

        if (auth.getEmailCodeSentAt() != null &&
                auth.getEmailCodeSentAt().isBefore(LocalDateTime.now().minusMinutes(10))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Код истёк. Запросите новый");
        }

        LoyaltyProgram program = loyaltyProgramRepository.findByClient(user)
                .orElseThrow(() -> new ResourceNotFoundException("Программа лояльности не найдена"));
        program.setActive(true);
        loyaltyProgramRepository.save(program);

        auth.setEmailConfirmed(true);
        auth.setEmailConfirmationCode(null);
        auth.setEmailCodeSentAt(null);
        authDataRepository.save(auth);
    }


}
