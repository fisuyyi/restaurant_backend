package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.AuthDataDTO.EmailConfirmationRequest;
import com.company.restaurant.backend.dto.LoginDTO;
import com.company.restaurant.backend.dto.SignUpUserDTO;
import com.company.restaurant.backend.model.User;
import com.company.restaurant.backend.payload.JwtResponse;

public interface AuthService {
    JwtResponse registerUser(SignUpUserDTO signUpUserDTO);
    JwtResponse loginUser(LoginDTO loginDTO);
    void sendEmailConfirmationCode(String Email);
    void confirmEmail(EmailConfirmationRequest request);
    void resendEmailConfirmationCode(String email);
    void confirmEmailChange(String oldEmail, String newEmail, String code);
    User getCurrentUser();
    void updateUnconfirmedEmail(String login, String newEmail);
    }
