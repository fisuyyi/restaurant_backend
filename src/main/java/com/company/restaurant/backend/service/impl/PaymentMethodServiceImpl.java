package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.PaymentMethodDTO;
import com.company.restaurant.backend.exception.ResourceNotFoundException;
import com.company.restaurant.backend.model.PaymentMethod;
import com.company.restaurant.backend.repository.OrderRepository;
import com.company.restaurant.backend.repository.PaymentMethodRepository;
import com.company.restaurant.backend.service.PaymentMethodService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentMethodServiceImpl implements PaymentMethodService {

    private final PaymentMethodRepository paymentMethodRepository;
    private final OrderRepository orderRepository;

    @Override
    @Transactional
    public PaymentMethodDTO create(PaymentMethodDTO dto) {
        String name = dto.getName().trim();

        // Проверка уникальности (без учёта регистра)
        boolean exists = paymentMethodRepository.existsByNameIgnoreCase(name);
        if (exists) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Метод оплаты с таким названием уже существует: " + name);
        }

        PaymentMethod method = new PaymentMethod();
        method.setName(name);
        method.setActive(dto.isActive());

        return toDto(paymentMethodRepository.save(method));
    }

    @Override
    @Transactional
    public PaymentMethodDTO update(Long id, PaymentMethodDTO dto) {
        PaymentMethod method = paymentMethodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Метод оплаты не найден"));

        String newName = dto.getName().trim();

        // Проверка на дубликат имени у других записей
        boolean nameTaken = paymentMethodRepository.existsByNameIgnoreCaseAndIdNot(newName, id);
        if (nameTaken) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Название уже занято другим методом оплаты: " + newName);
        }

        method.setName(newName);
        method.setActive(dto.isActive());

        return toDto(paymentMethodRepository.save(method));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        PaymentMethod method = paymentMethodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Метод оплаты не найден"));

        boolean usedInOrders = orderRepository.existsByPaymentMethod(method);
        if (usedInOrders) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя удалить метод оплаты, который уже используется в заказах");
        }

        paymentMethodRepository.delete(method);
    }

    @Override
    public PaymentMethodDTO getById(Long id) {
        return paymentMethodRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Метод оплаты не найден"));
    }

    @Override
    public List<PaymentMethodDTO> getAll() {
        return paymentMethodRepository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<PaymentMethodDTO> getPaged(Boolean active, String name, int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<PaymentMethod> pageResult;

        if (name != null && !name.isBlank()) {
            if (active == null) {
                pageResult = paymentMethodRepository.findByNameContainingIgnoreCase(name, pageable);
            } else {
                pageResult = paymentMethodRepository.findByActiveAndNameContainingIgnoreCase(active, name, pageable);
            }
        } else {
            if (active == null) {
                pageResult = paymentMethodRepository.findAll(pageable);
            } else {
                pageResult = paymentMethodRepository.findByActive(active, pageable);
            }
        }

        return pageResult.map(this::toDto);
    }


    @Override
    public List<PaymentMethodDTO> getAllActive() {
        List<PaymentMethod> methods = paymentMethodRepository.findByActiveTrue();

        return methods.stream()
                .map(method -> {
                    PaymentMethodDTO dto = new PaymentMethodDTO();
                    dto.setId(method.getId());
                    dto.setName(method.getName());
                    dto.setActive(method.isActive());
                    return dto;
                })
                .toList();
    }




    private PaymentMethodDTO toDto(PaymentMethod method) {
        return new PaymentMethodDTO(method.getId(), method.getName(), method.isActive());
    }
}
