package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.ReviewDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ReviewService {
    ReviewDTO createReview(ReviewDTO reviewDTO);
    Page<ReviewDTO> getAllReviews(Integer rating, Boolean confirmed, int page, int size, String sortBy, String direction);
    ReviewDTO getReviewById(Long id);
    ReviewDTO updateReview(Long id, ReviewDTO reviewDTO);
    void deleteReview(Long id);
    ReviewDTO confirmReview(Long id, boolean confirmed);
    Page<ReviewDTO> getAllReviewsFiltered(Integer rating, Boolean confirmed, Long dishId, int page, int size, String sortBy, String direction);

}
