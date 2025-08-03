package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.LoyaltyProgram.LoyaltyTransactionDTO;
import com.company.restaurant.backend.exception.ResourceNotFoundException;
import com.company.restaurant.backend.model.*;
import com.company.restaurant.backend.repository.*;
import com.company.restaurant.backend.service.LoyaltyLevelService;
import com.company.restaurant.backend.service.LoyaltyTransactionService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LoyaltyTransactionServiceImpl implements LoyaltyTransactionService {

    private final LoyaltyTransactionRepository loyaltyTransactionRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final LoyaltyProgramRepository loyaltyProgramRepository;
    private final LoyaltyLevelService loyaltyLevelService;
    private final AuthDataRepository authDataRepository;

    @Override
    @Transactional
    public LoyaltyTransactionDTO create(LoyaltyTransactionDTO dto) {
        User client = userRepository.findById(dto.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Клиент не найден"));

        if (client.getBirthDate() == null || client.getBirthDate().plusYears(18).isAfter(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Клиент должен быть старше 18 лет");
        }

        Order order = null;
        if (dto.getOrderId() != null) {
            order = orderRepository.findById(dto.getOrderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Заказ не найден"));
        }

        if (dto.getPoints() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Количество баллов не может быть отрицательным");
        }

        if (dto.getDateTime().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Дата транзакции не может быть в будущем");
        }

        LoyaltyProgram program = loyaltyProgramRepository.findByClient(client)
                .orElseThrow(() -> new ResourceNotFoundException("У клиента нет программы лояльности"));

        if (dto.isCredit()) {
            if (dto.getExpirationDate() != null && dto.getExpirationDate().isBefore(dto.getDateTime().toLocalDate())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Дата истечения не может быть раньше даты зачисления");
            }

            program.setPoints(program.getPoints() + dto.getPoints());
        } else {
            if (program.getPoints() < dto.getPoints()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Недостаточно баллов для списания");
            }


            dto.setExpirationDate(null);
            dto.setNonExpiring(false);

            program.setPoints(program.getPoints() - dto.getPoints());
        }

        LoyaltyTransaction tx = new LoyaltyTransaction();
        tx.setClient(client);
        tx.setOrder(order);
        tx.setPoints(dto.getPoints());
        tx.setCredit(dto.isCredit());
        tx.setDateTime(dto.getDateTime());
        tx.setExpirationDate(dto.isNonExpiring() ? null : dto.getExpirationDate());
        tx.setNonExpiring(dto.isNonExpiring());

        loyaltyProgramRepository.save(program);
        loyaltyLevelService.updateClientLevelIfNeeded(client);


        return toDto(loyaltyTransactionRepository.save(tx));
    }

    @Override
    public Page<LoyaltyTransactionDTO> getTransactionsPaged(Long clientId, Long orderId, Boolean isCredit,
                                                            int page, int size, String sortBy, String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        PageRequest pageable = PageRequest.of(page, size, sort);

        List<LoyaltyTransaction> all = loyaltyTransactionRepository.findAll();

        List<LoyaltyTransactionDTO> filtered = all.stream()
                .filter(tx -> clientId == null || tx.getClient().getId().equals(clientId))
                .filter(tx -> orderId == null || (tx.getOrder() != null && tx.getOrder().getId().equals(orderId)))
                .filter(tx -> isCredit == null || tx.isCredit() == isCredit)
                .map(this::toDto)
                .sorted((t1, t2) -> {
                    return switch (sortBy) {
                        case "points" -> direction.equalsIgnoreCase("desc")
                                ? Integer.compare(t2.getPoints(), t1.getPoints())
                                : Integer.compare(t1.getPoints(), t2.getPoints());
                        case "dateTime" -> direction.equalsIgnoreCase("desc")
                                ? t2.getDateTime().compareTo(t1.getDateTime())
                                : t1.getDateTime().compareTo(t2.getDateTime());
                        case "expirationDate" -> direction.equalsIgnoreCase("desc")
                                ? compareNullable(t2.getExpirationDate(), t1.getExpirationDate())
                                : compareNullable(t1.getExpirationDate(), t2.getExpirationDate());
                        default -> 0;
                    };
                })
                .toList();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        List<LoyaltyTransactionDTO> content = (start > end) ? List.of() : filtered.subList(start, end);

        return new PageImpl<>(content, pageable, filtered.size());
    }

    private int compareNullable(LocalDate d1, LocalDate d2) {
        if (d1 == null && d2 == null) return 0;
        if (d1 == null) return -1;
        if (d2 == null) return 1;
        return d1.compareTo(d2);
    }


    @Override
    public LoyaltyTransactionDTO update(Long id, LoyaltyTransactionDTO dto) {
        LoyaltyTransaction tx = loyaltyTransactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Транзакция не найдена"));

        if (!tx.getClient().getId().equals(dto.getClientId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя изменить клиента");
        }
        if (tx.isCredit() != dto.isCredit()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя изменить тип транзакции (зачисление/списание)");
        }

        if (dto.getPoints() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Количество баллов не может быть отрицательным");
        }

        if (dto.getDateTime().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Дата транзакции не может быть в будущем");
        }

        // 🔎 Проверка expirationDate
        if (dto.isCredit()) {
            if (dto.getExpirationDate() != null && dto.getExpirationDate().isBefore(dto.getDateTime().toLocalDate())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Дата истечения не может быть раньше даты зачисления");
            }
        } else {
            dto.setExpirationDate(null);
            dto.setNonExpiring(false);
        }


        Order order = null;
        if (dto.getOrderId() != null) {
            order = orderRepository.findById(dto.getOrderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Заказ не найден"));
        }

        tx.setPoints(dto.getPoints());
        tx.setDateTime(dto.getDateTime());
        tx.setExpirationDate(dto.isNonExpiring() ? null : dto.getExpirationDate());
        tx.setNonExpiring(dto.isNonExpiring());
        tx.setOrder(order);

        return toDto(loyaltyTransactionRepository.save(tx));
    }



    @Override
    public void delete(Long id) {
        loyaltyTransactionRepository.deleteById(id);
    }

    @Override
    public LoyaltyTransactionDTO getById(Long id) {
        return loyaltyTransactionRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Транзакция не найдена"));
    }

    @Override
    public List<LoyaltyTransactionDTO> getAll() {
        return loyaltyTransactionRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<LoyaltyTransactionDTO> getByClientLogin(String login) {
        AuthData authData = authDataRepository.findByLogin(login)
                .orElseThrow(() -> new EntityNotFoundException("Клиент с логином не найден: " + login));
        User client = authData.getUser();

        List<LoyaltyTransaction> transactions = loyaltyTransactionRepository.findByClient(client);

        return transactions.stream()
                .map(transaction -> {
                    LoyaltyTransactionDTO dto = new LoyaltyTransactionDTO();
                    dto.setId(transaction.getId());
                    dto.setClientId(client.getId());
                    dto.setClientName(client.getFirstName() + " " + client.getLastName());
                    dto.setOrderId(transaction.getOrder() != null ? transaction.getOrder().getId() : null);
                    dto.setDateTime(transaction.getDateTime());
                    dto.setPoints(transaction.getPoints());
                    dto.setCredit(transaction.isCredit());
                    dto.setClientEmail(client.getEmail());
                    dto.setClientPhone(client.getPhone());
                    return dto;
                })
                .toList();
    }


    private LoyaltyTransactionDTO toDto(LoyaltyTransaction tx) {
        LoyaltyTransactionDTO dto = new LoyaltyTransactionDTO();
        dto.setId(tx.getId());
        dto.setClientName(tx.getClient().getFirstName() + " " + tx.getClient().getLastName());
        dto.setClientEmail(tx.getClient().getEmail());
        dto.setClientPhone(tx.getClient().getPhone());
        dto.setClientId(tx.getClient().getId());
        dto.setOrderId(tx.getOrder() != null ? tx.getOrder().getId() : null);
        dto.setPoints(tx.getPoints());
        dto.setCredit(tx.isCredit());
        dto.setDateTime(tx.getDateTime());
        dto.setExpirationDate(tx.getExpirationDate());
        dto.setNonExpiring(tx.isNonExpiring());


        return dto;
    }

}
