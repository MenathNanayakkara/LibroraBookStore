package com.librorabookstore.service;

import com.librorabookstore.model.Feedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface FeedbackService {

    Feedback saveFeedback(Feedback feedback);

    Feedback updateFeedbackResponse(Long id, String response);

    void deleteFeedback(Long id);

    Feedback getFeedbackById(Long id);

    List<Feedback> getAllFeedbacks();

    Page<Feedback> getFeedbacksPaginated(Pageable pageable);

    Page<Feedback> getCustomerFeedbacks(Long customerId, Pageable pageable);

    Page<Feedback> getFeedbacksByStatus(boolean isResponded, Pageable pageable);

    Page<Feedback> searchFeedbacks(String keyword, Pageable pageable);

    List<Feedback> getRecentFeedbacks(int count);
}
