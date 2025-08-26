package com.librorabookstore.service.impl;

import com.librorabookstore.model.Review;
import com.librorabookstore.repository.ReviewRepository;
import com.librorabookstore.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Override
    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    @Override
    public Page<Review> getReviewsPaginated(Pageable pageable) {
        return reviewRepository.findAll(pageable);
    }

    @Override
    public Page<Review> searchReviews(String keyword, Pageable pageable) {
        return reviewRepository.searchReviews(keyword, pageable);
    }

    @Override
    public Review getReviewById(Long id) {
        return reviewRepository.findById(id).orElse(null);
    }

    @Override
    public List<Review> getReviewsByBook(Long bookId) {
        return reviewRepository.findByBookId(bookId);
    }

    @Override
    public List<Review> getReviewsByCustomer(Long customerId) {
        return reviewRepository.findByCustomerId(customerId);
    }

    @Override
    public Map<String, Object> getAverageRatingForBook(Long bookId) {
        Map<String, Object> result = new HashMap<>();
        Double averageRating = reviewRepository.getAverageRatingByBookId(bookId);
        long reviewCount = reviewRepository.countByBookId(bookId);

        result.put("bookId", bookId);
        result.put("averageRating", averageRating != null ? Math.round(averageRating * 100.0) / 100.0 : 0.0);
        result.put("reviewCount", reviewCount);

        return result;
    }

    @Override
    public Review saveReview(Review review) {
        return reviewRepository.save(review);
    }

    @Override
    public Review updateReview(Long id, Review review) {
        Review existingReview = getReviewById(id);
        if (existingReview != null) {
            review.setId(id);
            review.setCreatedAt(existingReview.getCreatedAt());
            return reviewRepository.save(review);
        }
        throw new RuntimeException("Review not found with id: " + id);
    }

    @Override
    public void deleteReview(Long id) {
        reviewRepository.deleteById(id);
    }

    @Override
    public long getReviewCount() {
        return reviewRepository.count();
    }

    @Override
    public Map<String, Object> getReviewStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalReviews", reviewRepository.count());
        stats.put("fiveStarReviews", reviewRepository.countByRating(5));
        stats.put("fourStarReviews", reviewRepository.countByRating(4));
        stats.put("threeStarReviews", reviewRepository.countByRating(3));
        stats.put("twoStarReviews", reviewRepository.countByRating(2));
        stats.put("oneStarReviews", reviewRepository.countByRating(1));

        // Calculate average rating
        List<Review> allReviews = getAllReviews();
        if (!allReviews.isEmpty()) {
            double averageRating = allReviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
            stats.put("averageRating", Math.round(averageRating * 100.0) / 100.0);
        } else {
            stats.put("averageRating", 0.0);
        }

        return stats;
    }
}
