package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByBooking_Manager_Id(Long managerId);
    List<Order> findByBooking_BookingDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    List<Order> findByBooking_Client_Id(Long clientId);
    Optional<Order> findByBooking(Booking booking);
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.items WHERE o.id = :id")
    Optional<Order> findByIdWithItems(@Param("id") Long id);
    boolean existsByIdAndItems_Dish(Long orderId, Dish dish);
    boolean existsByPaymentMethod(PaymentMethod method);
    List<Order> findByOrderDateTimeBetween(LocalDateTime from, LocalDateTime to);

}
