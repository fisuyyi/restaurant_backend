package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.UserDTOuser;
import com.company.restaurant.backend.model.AuthData;
import com.company.restaurant.backend.model.Role;
import com.company.restaurant.backend.model.User;
import com.company.restaurant.backend.repository.AuthDataRepository;
import com.company.restaurant.backend.repository.RefreshTokenRepository;
import com.company.restaurant.backend.repository.RoleRepository;
import com.company.restaurant.backend.repository.UserRepository;
import com.company.restaurant.backend.service.AuthService;
import com.company.restaurant.backend.service.UserService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AuthDataRepository authDataRepository;
    private final AuthService authService;
    private final RefreshTokenRepository refreshTokenRepository;


    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository, AuthDataRepository authDataRepository, AuthService authService, RefreshTokenRepository refreshTokenRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.authDataRepository = authDataRepository;
        this.authService = authService;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Override
    public Optional<UserDTOuser> findById(Long id) {
        return userRepository.findById(id).map(this::convertToDto);
    }

    @Override
    public Optional<UserDTOuser> findByLogin(String login) {
        return authDataRepository.findByLogin(login)
                .map(AuthData::getUser)
                .map(this::convertToDto);
    }


    @Override
    public Page<UserDTOuser> getAllUsers(int page, int size, String sortBy, String direction, String roleName, String keyword) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        PageRequest pageable = PageRequest.of(page, size, sort);

        Page<User> usersPage;

        if (keyword != null && !keyword.isBlank()) {
            usersPage = userRepository.findByFullNameOrPhoneOrEmail(keyword, pageable);
        } else if (roleName != null && !roleName.isBlank()) {
            usersPage = userRepository.findByRole_NameIgnoreCase(roleName, pageable);
        } else {
            usersPage = userRepository.findAll(pageable);
        }

        return usersPage.map(this::convertToDto);
    }






    @Override
    public UserDTOuser save(UserDTOuser userDTO) {
        User user = new User();
        user.setFirstName(userDTO.getFirstName());
        user.setLastName(userDTO.getLastName());
        user.setMiddleName(userDTO.getMiddleName());
        user.setPhone(userDTO.getPhone());
        user.setEmail(userDTO.getEmail());
        user.setActive(true);
        user.setBirthDate(userDTO.getBirthDate());
        Role role = roleRepository.findById(userDTO.getRoleId())
                .orElseThrow(() -> new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Роль не найдена"));
        user.setRole(role);

        return convertToDto(userRepository.save(user));
    }

    @Override
    public UserDTOuser updateUser(Long id, UserDTOuser userDTO) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        if (userDTO.getFirstName() != null) user.setFirstName(userDTO.getFirstName());
        if (userDTO.getLastName() != null) user.setLastName(userDTO.getLastName());
        if (userDTO.getMiddleName() != null) user.setMiddleName(userDTO.getMiddleName());

        if (userDTO.getPhone() != null) {
            if (userRepository.findByPhone(userDTO.getPhone()).isPresent()
                    && !user.getPhone().equals(userDTO.getPhone())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Этот телефон уже используется");
            }
            user.setPhone(userDTO.getPhone());
        }

        if (userDTO.getBirthDate() != null) {
            if (Period.between(userDTO.getBirthDate(), LocalDate.now()).getYears() < 18) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Регистрация доступна только лицам старше 18 лет");
            }
            user.setBirthDate(userDTO.getBirthDate());
        }

        if (userDTO.getEmail() != null && !userDTO.getEmail().equals(user.getEmail())) {
            if (userRepository.findByEmail(userDTO.getEmail()).isPresent()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Этот email уже используется");
            }

            user.setEmail(userDTO.getEmail());

            userRepository.save(user);

            authService.sendEmailConfirmationCode(user.getEmail());

            return convertToDto(user);
        }

        return convertToDto(userRepository.save(user));
    }


    @Override
    public UserDTOuser updateUserRole(Long id, Long roleId) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Пользователь не найден"));

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Роль не найдена"));

        user.setRole(role);
        return convertToDto(userRepository.save(user));
    }




    @Transactional
    @Override
    public void deactivateUser(Long id) {
        Long currentUserId = authService.getCurrentUser().getId();

        if (id.equals(currentUserId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Вы не можете деактивировать собственную учетную запись"
            );
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        user.setActive(false);
        userRepository.save(user);

        refreshTokenRepository.deleteAllByUser_Id(id);

    }


    @Override
    @Transactional
    public void deleteUserCompletely(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        authDataRepository.findByLogin(user.getEmail()).ifPresent(authDataRepository::delete);
        userRepository.delete(user);
    }

    @Override
    public void activateUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
        user.setActive(true);
        userRepository.save(user);
    }




    private UserDTOuser convertToDto(User user) {
        return new UserDTOuser(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getMiddleName(),
                user.getPhone(),
                user.getEmail(),
                user.isActive(),
                user.getBirthDate(),
                user.getRole().getId()
        );
    }


}



