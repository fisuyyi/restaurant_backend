package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.Booking.BookingDTO;
import com.company.restaurant.backend.dto.Booking.BookingCreateDTO;
import com.company.restaurant.backend.dto.Booking.TimeSlotDTO;
import com.company.restaurant.backend.model.*;
import com.company.restaurant.backend.repository.*;
import com.company.restaurant.backend.service.BookingService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final RestaurantTableRepository tableRepository;
    private final StatusRepository statusRepository;
    private final StatusTypeRepository statusTypeRepository;
    private final OrderRepository orderRepository;

    @Override
    @Transactional
    public BookingDTO createBooking(BookingCreateDTO bookingCreateDTO) {
        LocalDateTime startBookingDate = bookingCreateDTO.bookingDate();

        // ✅ Проверка: нельзя бронировать с 00:01 до 09:00
        int hour = startBookingDate.getHour();
        if (hour >= 0 && hour <= 9) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Бронирование возможно только с 09:00 до 00:00!");
        }

        LocalDateTime now = LocalDateTime.now();

        // ✅ Проверки дат
        if (bookingCreateDTO.bookingDate().isBefore(now)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя бронировать на прошедшее время!");
        }
        if (bookingCreateDTO.bookingDate().isAfter(now.plusDays(31))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Бронирование не может быть на более чем 1 день вперёд!");
        }

        LocalDateTime endBookingDate = bookingCreateDTO.endBookingDate() != null ? bookingCreateDTO.endBookingDate() : startBookingDate.plusHours(1);

        // ✅ Минимальная длительность бронирования
        if (endBookingDate.isBefore(startBookingDate.plusHours(1))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Минимальная продолжительность бронирования — 1 час!");
        }

        LocalDateTime lastMomentOfDay = startBookingDate.toLocalDate().atTime(23, 59);
        if (endBookingDate.isAfter(lastMomentOfDay)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Бронирование не может заканчиваться позже 23:59 текущего дня!");
        }

        // ✅ Проверка занятости столика
        RestaurantTable table = tableRepository.findById(bookingCreateDTO.tableId())
                .orElseThrow(() -> new EntityNotFoundException("Столик не найден"));



        // Прочие проверки для клиента и менеджера
        User client = null;
        User manager = null;

        if (bookingCreateDTO.clientId() != null) {
            // ✅ Клиент бронирует сам
            client = userRepository.findById(bookingCreateDTO.clientId())
                    .orElseThrow(() -> new EntityNotFoundException("Клиент не найден"));

            if (!"CLIENT".equals(client.getRole().getName())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Только клиенты могут бронировать столик!");
            }

            LocalDateTime startOfDay = bookingCreateDTO.bookingDate().toLocalDate().atStartOfDay();
            LocalDateTime endOfDay = startOfDay.plusDays(1);
            List<Booking> clientBookings = bookingRepository.findByClient_IdAndBookingDateBetween(
                    client.getId(), startOfDay, endOfDay
            );

            if (clientBookings.size() >= 2) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Вы не можете забронировать более 2 раз в день!");
            }


        } else if (bookingCreateDTO.managerId() != null) {
            // ✅ Менеджер бронирует столик
            manager = userRepository.findById(bookingCreateDTO.managerId())
                    .orElseThrow(() -> new EntityNotFoundException("Менеджер не найден"));

            if (!"MANAGER".equals(manager.getRole().getName())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Только менеджеры могут бронировать столики для клиентов!");
            }

            // ✅ Проверяем, есть ли клиент с указанным номером телефона
            if (bookingCreateDTO.guestPhone() != null) {
                client = userRepository.findByPhone(bookingCreateDTO.guestPhone()).orElse(null);
            }

            if (client != null) {
                // ✅ Менеджер бронирует для зарегистрированного клиента
                bookingCreateDTO = new BookingCreateDTO(
                        client.getId(),
                        null,
                        null,
                        bookingCreateDTO.tableId(),
                        bookingCreateDTO.bookingDate(),
                        endBookingDate,
                        bookingCreateDTO.peopleCount(),
                        bookingCreateDTO.managerId(),
                        bookingCreateDTO.comment()
                );

            } else {
                // ✅ Гостевое бронирование, если клиент не найден
                if (bookingCreateDTO.guestName() == null || bookingCreateDTO.guestPhone() == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Для незарегистрированного гостя необходимо указать имя и телефон");
                }
            }
        }

        StatusType statusType = statusTypeRepository.findByName("BOOKING")
                .orElseThrow(() -> new RuntimeException("Тип статуса 'BOOKING' не найден"));

        Status status = statusRepository.findByContentAndStatusType("Новое бронирование", statusType)
                .orElseThrow(() -> new EntityNotFoundException("Статус 'NEW' не найден"));

        // ✅ Создаем бронирование
        Booking booking = new Booking();
        booking.setClient(client);
        booking.setGuestName(bookingCreateDTO.guestName());
        booking.setGuestPhone(bookingCreateDTO.guestPhone());
        booking.setTable(table);
        booking.setBookingDate(bookingCreateDTO.bookingDate());
        booking.setEndBookingDate(endBookingDate);
        booking.setPeopleCount(bookingCreateDTO.peopleCount());
        booking.setStatus(status);
        booking.setManager(manager);
        booking.setComment(bookingCreateDTO.comment());

        return convertToDto(bookingRepository.save(booking));
    }






    @Override
    public Page<BookingDTO> getBookingsPaged(Long clientId, Long managerId, String phone, LocalDate date, String status,
                                             int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        List<BookingDTO> filtered = bookingRepository.findAll().stream()
                .filter(b -> clientId == null || (b.getClient() != null && b.getClient().getId().equals(clientId)))
                .filter(b -> managerId == null || (b.getManager() != null && b.getManager().getId().equals(managerId)))
                .filter(b -> {
                    if (phone == null) return true;

                    boolean matchesGuest = b.getGuestPhone() != null && b.getGuestPhone().equals(phone);
                    boolean matchesClient = b.getClient() != null && b.getClient().getPhone().equals(phone);

                    return matchesGuest || matchesClient;
                })
                .filter(b -> date == null || b.getBookingDate().toLocalDate().equals(date))
                .filter(b -> status == null || b.getStatus().getContent().equalsIgnoreCase(status))
                .sorted(getBookingComparator(sortBy, direction))
                .map(this::convertToDto)
                .toList();

        int start = Math.min((int) pageable.getOffset(), filtered.size());
        int end = Math.min((start + pageable.getPageSize()), filtered.size());
        List<BookingDTO> pageContent = filtered.subList(start, end);

        return new PageImpl<>(pageContent, pageable, filtered.size());
    }


    private Comparator<Booking> getBookingComparator(String sortBy, String direction) {
        Comparator<Booking> comparator = switch (sortBy) {
            case "bookingDate" -> Comparator.comparing(Booking::getBookingDate);
            case "endBookingDate" -> Comparator.comparing(Booking::getEndBookingDate);
            case "peopleCount" -> Comparator.comparing(Booking::getPeopleCount);
            default -> Comparator.comparing(Booking::getId);
        };
        return direction.equalsIgnoreCase("desc") ? comparator.reversed() : comparator;
    }





    @Override
    public BookingDTO getBookingById(Long id) {
        return bookingRepository.findById(id)
                .map(this::convertToDto)
                .orElseThrow(() -> new EntityNotFoundException("Бронирование не найдено"));
    }

    @Override
    public List<BookingDTO> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingDTO> getBookingsByClient(Long clientId) {
        return bookingRepository.findByClient_Id(clientId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingDTO> getBookingsByManager(Long managerId) {
        return bookingRepository.findByManager_Id(managerId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingDTO> getBookingsByPhone(String phone) {
        return bookingRepository.findByGuestPhone(phone).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingDTO> getBookingsByDate(LocalDate date) {
        return bookingRepository.findByBookingDateBetween(date.atStartOfDay(), date.plusDays(1).atStartOfDay()).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public BookingDTO updateBooking(Long id, BookingCreateDTO bookingCreateDTO) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Бронирование не найдено"));

        LocalDateTime now = LocalDateTime.now();

        // ✅ Проверки на прошедшую дату
        if (bookingCreateDTO.bookingDate().isBefore(now)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя обновить бронирование на прошедшее время!");
        }
        if (bookingCreateDTO.endBookingDate().isBefore(now)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Дата окончания бронирования не может быть в прошлом!");
        }
        if (bookingCreateDTO.bookingDate().isAfter(bookingCreateDTO.endBookingDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Время окончания бронирования должно быть позже начала!");
        }

        // ✅ Если endBookingDate не передано, установим его автоматически через 1 час от начала бронирования
        LocalDateTime endBookingDate = bookingCreateDTO.endBookingDate() != null ? bookingCreateDTO.endBookingDate() : bookingCreateDTO.bookingDate().plusHours(1);

        // Минимальная длительность бронирования – 1 час
        if (endBookingDate.isBefore(bookingCreateDTO.bookingDate().plusHours(1))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Минимальная продолжительность бронирования — 1 час!");
        }

        LocalDateTime lastMomentOfDay = bookingCreateDTO.bookingDate().toLocalDate().atTime(23, 59);
        if (endBookingDate.isAfter(lastMomentOfDay)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Бронирование не может заканчиваться позже 23:59 текущего дня!");
        }

        // ✅ Проверка занятости столика
        RestaurantTable table = tableRepository.findById(bookingCreateDTO.tableId())
                .orElseThrow(() -> new EntityNotFoundException("Столик не найден"));



        User client = null;
        User manager = null;

        if (bookingCreateDTO.clientId() != null) {
            client = userRepository.findById(bookingCreateDTO.clientId())
                    .orElseThrow(() -> new EntityNotFoundException("Клиент не найден"));

            if (!"CLIENT".equals(client.getRole().getName())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Только клиенты могут обновлять свое бронирование!");
            }

        } else if (bookingCreateDTO.managerId() != null) {
            manager = userRepository.findById(bookingCreateDTO.managerId())
                    .orElseThrow(() -> new EntityNotFoundException("Менеджер не найден"));

            if (!"MANAGER".equals(manager.getRole().getName())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Только менеджеры могут обновлять бронирования!");
            }

            if (bookingCreateDTO.bookingDate().isBefore(booking.getBookingDate())) {
                // Если новое время раньше старого, проверяем свободен ли столик между новым временем и старым
                boolean hasConflictingBooking = bookingRepository.existsByTable_IdAndBookingDateBetween(
                        bookingCreateDTO.tableId(),
                        bookingCreateDTO.bookingDate().minusMinutes(15),
                        booking.getBookingDate().plusMinutes(15)
                );
                if (hasConflictingBooking) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Столик должен быть свободен минимум 15 минут между бронированиями!");
                }
            }

            if (bookingCreateDTO.guestPhone() != null) {
                client = userRepository.findByPhone(bookingCreateDTO.guestPhone()).orElse(null);
            }

            if (client != null) {
                bookingCreateDTO = new BookingCreateDTO(
                        client.getId(),
                        null,
                        null,
                        bookingCreateDTO.tableId(),
                        bookingCreateDTO.bookingDate(),
                        endBookingDate,
                        bookingCreateDTO.peopleCount(),
                        bookingCreateDTO.managerId(),
                        bookingCreateDTO.comment()
                );
            } else {
                if (bookingCreateDTO.guestName() == null || bookingCreateDTO.guestPhone() == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Для незарегистрированного гостя необходимо указать имя и телефон");
                }
            }
        }

        StatusType statusType = statusTypeRepository.findByName("BOOKING")
                .orElseThrow(() -> new RuntimeException("Тип статуса 'BOOKING' не найден"));

        Status status = statusRepository.findByContentAndStatusType("Новое бронирование", statusType)
                .orElseThrow(() -> new EntityNotFoundException("Статус 'NEW' не найден"));

        booking.setClient(client);
        booking.setGuestName(bookingCreateDTO.guestName());
        booking.setGuestPhone(bookingCreateDTO.guestPhone());
        booking.setTable(table);
        booking.setBookingDate(bookingCreateDTO.bookingDate());
        booking.setEndBookingDate(endBookingDate);
        booking.setPeopleCount(bookingCreateDTO.peopleCount());
        booking.setStatus(status);
        booking.setManager(manager);
        booking.setComment(bookingCreateDTO.comment());

        return convertToDto(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public void deleteBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Бронирование не найдено"));

        // 🔒 Запрет на удаление бронирования, если оно уже обслужено
        if ("Обслужен".equalsIgnoreCase(booking.getStatus().getContent())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Невозможно удалить обслуженное бронирование!");
        }

        // 🔒 Запрет на удаление, если к бронированию привязан заказ
        if (orderRepository.findByBooking(booking).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Невозможно удалить бронирование, так как к нему привязан заказ!");
        }

        bookingRepository.delete(booking);
    }


    @Override
    public List<BookingDTO> getOccupiedBookings(Long tableId, LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

        List<Booking> bookings = bookingRepository.findOccupiedBookings(tableId, startOfDay, endOfDay);
        return bookings.stream().map(this::convertToDto).toList();
    }





    @Override
    @Transactional
    public BookingDTO updateBookingStatus(Long id, String newStatus) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Бронирование не найдено"));

        StatusType statusType = statusTypeRepository.findByName("BOOKING")
                .orElseThrow(() -> new RuntimeException("Тип статуса 'BOOKING' не найден"));

        Status status = statusRepository.findByContentAndStatusType(newStatus, statusType)
                .orElseThrow(() -> new EntityNotFoundException("Статус '" + newStatus + "' не найден"));

        booking.setStatus(status);
        return convertToDto(bookingRepository.save(booking));
    }

    private BookingDTO convertToDto(Booking booking) {

        String clientName = null;
        String clientPhone = null;
        if (booking.getClient() != null) {
            clientName = booking.getClient().getFirstName() + " " + booking.getClient().getLastName();
            clientPhone = booking.getClient().getPhone();
        }


        return new BookingDTO(
                booking.getId(),
                booking.getClient() != null ? booking.getClient().getId() : null,
                booking.getGuestName(),
                booking.getGuestPhone(),
                booking.getTable().getId(),
                booking.getTable().getTableNumber(),
                booking.getBookingDate(),
                booking.getEndBookingDate(),
                booking.getPeopleCount(),
                booking.getStatus().getContent(),
                booking.getManager() != null ? booking.getManager().getId() : null,
                booking.getComment(),
                clientName,
                clientPhone
        );
    }

}
