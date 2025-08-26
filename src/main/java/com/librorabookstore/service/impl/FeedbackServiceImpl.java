package com.librorabookstore.service.impl;

import com.librorabookstore.model.Feedback;
import com.librorabookstore.repository.FeedbackRepository;
import com.librorabookstore.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FeedbackServiceImpl implements FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Override
    public Feedback saveFeedback(Feedback feedback) {
        return feedbackRepository.save(feedback);
    }

    @Override
    public Feedback updateFeedbackResponse(Long id, String response) {
        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Feedback not found with id: " + id));

        feedback.setResponse(response);
        return feedbackRepository.save(feedback);
    }

    @Override
    public void deleteFeedback(Long id) {
        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Feedback not found with id: " + id));
        feedbackRepository.delete(feedback);
    }

    @Override
    public Feedback getFeedbackById(Long id) {
        return feedbackRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Feedback not found with id: " + id));
    }

    @Override
    public List<Feedback> getAllFeedbacks() {
        return feedbackRepository.findAll();
    }

    @Override
    public Page<Feedback> getFeedbacksPaginated(Pageable pageable) {
        return feedbackRepository.findAll(pageable);
    }

    @Override
    public Page<Feedback> getCustomerFeedbacks(Long customerId, Pageable pageable) {
        return feedbackRepository.findByCustomerId(customerId, pageable);
    }

    @Override
    public Page<Feedback> getFeedbacksByStatus(boolean isResponded, Pageable pageable) {
        return feedbackRepository.findByIsResponded(isResponded, pageable);
    }

    @Override
    public Page<Feedback> searchFeedbacks(String keyword, Pageable pageable) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return feedbackRepository.findAll(pageable);
        }
        return feedbackRepository.searchFeedbacks(keyword.trim(), pageable);
    }

    @Override
    public List<Feedback> getRecentFeedbacks(int count) {
        return feedbackRepository.findTop5ByOrderByCreatedAtDesc();
    }
}
