package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.AuthDataDTO.RoleDTO;
import com.company.restaurant.backend.exception.ResourceNotFoundException;
import com.company.restaurant.backend.exception.ValidationException;
import com.company.restaurant.backend.model.Role;
import com.company.restaurant.backend.repository.RoleRepository;
import com.company.restaurant.backend.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    @Override
    public RoleDTO createRole(RoleDTO roleDTO) {
        if (roleRepository.existsByName(roleDTO.getName())) {
            throw new ValidationException("Роль с таким названием уже существует");
        }

        Role role = new Role();
        role.setName(roleDTO.getName());
        Role savedRole = roleRepository.save(role);
        return mapToDTO(savedRole);
    }

    @Override
    public List<RoleDTO> getAllRoles() {
        return roleRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public RoleDTO getRoleById(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Роль не найдена"));
        return mapToDTO(role);
    }

    @Override
    public RoleDTO updateRole(Long id, RoleDTO roleDTO) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Роль не найдена"));

        if (role.getName().equalsIgnoreCase("ADMIN") || role.getName().equalsIgnoreCase("CLIENT")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Системные роли нельзя удалить");
        }


        if (roleRepository.existsByName(roleDTO.getName()) && !role.getName().equals(roleDTO.getName())) {
            throw new ValidationException("Роль с таким названием уже существует");
        }

        role.setName(roleDTO.getName());
        Role updatedRole = roleRepository.save(role);
        return mapToDTO(updatedRole);
    }

    @Override
    public void deleteRole(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Роль не найдена"));

        if (!role.getUsers().isEmpty()) {
            throw new ValidationException("Невозможно удалить роль, так как она используется пользователями");
        }

        roleRepository.delete(role);
    }

    private RoleDTO mapToDTO(Role role) {
        RoleDTO dto = new RoleDTO();
        dto.setId(role.getId());
        dto.setName(role.getName());
        return dto;
    }
}
