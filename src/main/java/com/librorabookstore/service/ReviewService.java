package com.librorabookstore.service;

import com.librorabookstore.model.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface ReviewService {

    List<Review> getAllReviews();

    Page<Review> getReviewsPaginated(Pageable pageable);

    Page<Review> searchReviews(String keyword, Pageable pageable);

    Review getReviewById(Long id);

    List<Review> getReviewsByBook(Long bookId);

    List<Review> getReviewsByCustomer(Long customerId);

    Map<String, Object> getAverageRatingForBook(Long bookId);

    Review saveReview(Review review);

    Review updateReview(Long id, Review review);

    void deleteReview(Long id);

    long getReviewCount();

    Map<String, Object> getReviewStats();
}
