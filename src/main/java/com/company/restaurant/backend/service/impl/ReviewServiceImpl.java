package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.ReviewDTO;
import com.company.restaurant.backend.exception.ResourceNotFoundException;
import com.company.restaurant.backend.model.*;
import com.company.restaurant.backend.repository.*;
import com.company.restaurant.backend.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final DishRepository dishRepository;
    private final OrderRepository orderRepository;


    @Override
    public ReviewDTO createReview(ReviewDTO reviewDTO) {
        User client = userRepository.findById(reviewDTO.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Клиент не найден"));

        Order order = orderRepository.findById(reviewDTO.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Заказ не найден"));



        Booking booking = order.getBooking();
        if (booking.getClient() == null || !booking.getClient().getId().equals(client.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Вы можете оставить отзыв только на заказы, которые вы делали.");
        }

        Review review = new Review();
        review.setClient(client);
        review.setOrder(order); // ✅ Привязываем отзыв к заказу

        if (reviewDTO.getDishId() != null && reviewDTO.getWaiterId() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Отзыв должен быть либо на блюдо, либо на официанта, но не на обоих одновременно!");
        }

        if (reviewDTO.getDishId() != null) {
            Dish dish = dishRepository.findById(reviewDTO.getDishId())
                    .orElseThrow(() -> new ResourceNotFoundException("Блюдо не найдено"));

            // ✅ Проверяем, было ли это блюдо в заказе
            boolean dishInOrder = orderRepository.existsByIdAndItems_Dish(order.getId(), dish);
            if (!dishInOrder) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Вы можете оставить отзыв только на блюда из вашего заказа.");
            }


            review.setDish(dish);
            review.setWaiter(null);
        } else if (reviewDTO.getWaiterId() != null) {
            User waiter = userRepository.findById(reviewDTO.getWaiterId())
                    .orElseThrow(() -> new ResourceNotFoundException("Официант не найден"));

            // ✅ Проверяем, обслуживал ли официант этот заказ
            if (!order.getWaiter().getId().equals(waiter.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Вы можете оставить отзыв только на официанта, который вас обслуживал.");
            }

            review.setWaiter(waiter);
            review.setDish(null);
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Отзыв должен быть либо на официанта, либо на блюдо");
        }

        if (reviewDTO.getDishId() != null) {
            boolean exists = reviewRepository.existsByClientIdAndOrderIdAndDishId(
                    client.getId(), order.getId(), reviewDTO.getDishId()
            );
            if (exists) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Вы уже оставили отзыв на это блюдо.");
            }
        }

        if (reviewDTO.getWaiterId() != null) {
            boolean exists = reviewRepository.existsByClientIdAndOrderIdAndWaiterId(
                    client.getId(), order.getId(), reviewDTO.getWaiterId()
            );
            if (exists) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Вы уже оставили отзыв на этого официанта.");
            }
        }


        review.setRating(reviewDTO.getRating());
        review.setComment(reviewDTO.getComment());
        review.setDateTime(LocalDateTime.now());
        review.setConfirmed(false);

        return mapToDTO(reviewRepository.save(review));
    }

    @Override
    public Page<ReviewDTO> getAllReviews(Integer rating, Boolean confirmed, int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        PageRequest pageable = PageRequest.of(page, size, sort);

        Page<Review> reviewPage;

        if (rating != null && confirmed != null) {
            reviewPage = reviewRepository.findByRatingAndConfirmed(rating, confirmed, pageable);
        } else if (rating != null) {
            reviewPage = reviewRepository.findByRating(rating, pageable);
        } else if (confirmed != null) {
            reviewPage = reviewRepository.findByConfirmed(confirmed, pageable);
        } else {
            reviewPage = reviewRepository.findAll(pageable);
        }

        return reviewPage.map(this::mapToDTO);
    }


    @Override
    public Page<ReviewDTO> getAllReviewsFiltered(Integer rating, Boolean confirmed, Long dishId, int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        PageRequest pageable = PageRequest.of(page, size, sort);

        Page<Review> reviewPage;

        if (dishId != null) {
            reviewPage = reviewRepository.findByDishId(dishId, pageable);
        } else if (rating != null && confirmed != null) {
            reviewPage = reviewRepository.findByRatingAndConfirmed(rating, confirmed, pageable);
        } else if (rating != null) {
            reviewPage = reviewRepository.findByRating(rating, pageable);
        } else if (confirmed != null) {
            reviewPage = reviewRepository.findByConfirmed(confirmed, pageable);
        } else {
            reviewPage = reviewRepository.findAll(pageable);
        }

        return reviewPage.map(this::mapToDTO);
    }




    @Override
    public ReviewDTO getReviewById(Long id) {
        return reviewRepository.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Отзыв не найден"));
    }

    @Override
    public ReviewDTO updateReview(Long id, ReviewDTO reviewDTO) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Отзыв не найден"));

        // ✅ Запрещаем менять заказ у отзыва
        if (!review.getOrder().getId().equals(reviewDTO.getOrderId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Вы не можете изменить заказ, к которому привязан отзыв.");
        }

        review.setComment(reviewDTO.getComment());
        review.setRating(reviewDTO.getRating());
        review.setConfirmed(reviewDTO.isConfirmed());

        return mapToDTO(reviewRepository.save(review));
    }

    @Override
    public void deleteReview(Long id) {
        reviewRepository.deleteById(id);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public ReviewDTO confirmReview(Long id, boolean confirmed) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Отзыв не найден"));

        review.setConfirmed(confirmed);
        return mapToDTO(reviewRepository.save(review));
    }

    private ReviewDTO mapToDTO(Review review) {
        ReviewDTO dto = new ReviewDTO();
        dto.setId(review.getId());
        dto.setClientId(review.getClient().getId());
        dto.setOrderId(review.getOrder().getId());
        dto.setDishId(review.getDish() != null ? review.getDish().getId() : null);
        dto.setWaiterId(review.getWaiter() != null ? review.getWaiter().getId() : null);
        dto.setRating(review.getRating());
        dto.setComment(review.getComment());
        dto.setDateTime(review.getDateTime());
        dto.setConfirmed(review.isConfirmed());


        if (review.getDish() != null) {
            dto.setDishName(review.getDish().getName());
        }
        if (review.getWaiter() != null) {
            dto.setWaiterFullName(review.getWaiter().getFirstName() + " " + review.getWaiter().getLastName());
        }

        dto.setClientFullName(review.getClient().getFirstName() + " " + review.getClient().getLastName());
        dto.setOrderNumber(String.valueOf(review.getOrder().getId())); // или review.getOrder().getNumber()
        dto.setContact("Почта: " + review.getClient().getEmail() + " Телефон: " + review.getClient().getPhone());
        return dto;
    }

}
