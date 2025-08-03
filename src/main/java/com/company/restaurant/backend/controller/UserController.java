package com.company.restaurant.backend.controller;

import com.company.restaurant.backend.dto.UserDTO;
import com.company.restaurant.backend.dto.UserDTOuser;
import com.company.restaurant.backend.dto.UserEmailDTO;
import com.company.restaurant.backend.model.AuthData;
import com.company.restaurant.backend.model.User;
import com.company.restaurant.backend.repository.AuthDataRepository;
import com.company.restaurant.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final AuthDataRepository authDataRepository;

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserDTOuser> getUser(@PathVariable Long id) {
        return userService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public Page<UserDTOuser> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "lastName") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) String keyword // 👈
    ) {
        return userService.getAllUsers(page, size, sortBy, direction, roleName, keyword);
    }



    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserDTOuser> createUser(@RequestBody UserDTOuser userDTO) {
        return ResponseEntity.ok(userService.save(userDTO));
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserDTOuser> updateUser(@PathVariable Long id, @RequestBody UserDTOuser userDTO) {
        return ResponseEntity.ok(userService.updateUser(id, userDTO));
    }

    @PutMapping("/{id}/role")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserDTOuser> updateUserRole(@PathVariable Long id, @RequestParam Long roleId) {
        return ResponseEntity.ok(userService.updateUserRole(id, roleId));
    }

    @PostMapping("/{id}/activate")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<String> activateUser(@PathVariable Long id) {
        userService.activateUser(id);
        return ResponseEntity.ok("Пользователь активирован");
    }

    @PostMapping("/{id}/deactivate")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<String> deactivateUser(@PathVariable Long id) {
        userService.deactivateUser(id);
        return ResponseEntity.ok("Пользователь деактивирован");
    }


    @DeleteMapping("/{id}/full-delete")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<String> deleteUserCompletely(@PathVariable Long id) {
        userService.deleteUserCompletely(id);
        return ResponseEntity.ok("Пользователь полностью удален");
    }

    @GetMapping("/email-by-login/{login}")
    public ResponseEntity<UserEmailDTO> getEmailByLogin(@PathVariable String login) {
        AuthData authData = authDataRepository.findByLogin(login)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        User user = authData.getUser();
        return ResponseEntity.ok(new UserEmailDTO(user.getId(), user.getEmail()));
    }

    @GetMapping("/secure/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("✅ Токен валиден, доступ разрешён");
    }


}
