package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByClientId(Long clientId);
    Page<Review> findByDishId(Long dishId, Pageable pageable);

    boolean existsByClientIdAndOrderIdAndDishId(Long clientId, Long orderId, Long dishId);
    boolean existsByClientIdAndOrderIdAndWaiterId(Long clientId, Long orderId, Long waiterId);
    List<Review> findByRating(Integer rating);
    List<Review> findByConfirmed(Boolean confirmed);
    List<Review> findByRatingAndConfirmed(Integer rating, Boolean confirmed);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.dish.id = :dishId AND r.confirmed = true")
    Double findAverageRatingByDishId(@Param("dishId") Long dishId);


    Page<Review> findByRatingAndConfirmed(Integer rating, Boolean confirmed, Pageable pageable);
    Page<Review> findByRating(Integer rating, Pageable pageable);
    Page<Review> findByConfirmed(Boolean confirmed, Pageable pageable);



}
