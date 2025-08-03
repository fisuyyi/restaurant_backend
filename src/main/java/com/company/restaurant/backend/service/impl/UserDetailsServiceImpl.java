package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.model.AuthData;
import com.company.restaurant.backend.repository.AuthDataRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final AuthDataRepository authDataRepository;

    public UserDetailsServiceImpl(AuthDataRepository authDataRepository) {
        this.authDataRepository = authDataRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        AuthData authData = authDataRepository.findByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));

        String role = authData.getUser().getRole().toString();

        return User.builder()
                .username(authData.getLogin())
                .password(authData.getPassword())
                .roles(role)
                .build();
    }
}
