package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.UserDTOuser;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;

public interface UserService {
    Optional<UserDTOuser> findById(Long id);
    Optional<UserDTOuser> findByLogin(String login);
    Page<UserDTOuser> getAllUsers(int page, int size, String sortBy, String direction, String roleName, String keyword);
    UserDTOuser save(UserDTOuser userDTO);
    UserDTOuser updateUser(Long id, UserDTOuser userDTO);
    UserDTOuser updateUserRole(Long id, Long roleId);
    void deactivateUser(Long id);
    void activateUser(Long id);
    void deleteUserCompletely(Long id); // Новый метод


}
