package com.librorabookstore.repository;

import com.librorabookstore.model.Feedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    Page<Feedback> findByCustomerId(Long customerId, Pageable pageable);

    Page<Feedback> findByIsResponded(boolean isResponded, Pageable pageable);

    @Query("SELECT f FROM Feedback f WHERE " +
            "f.message LIKE %:keyword% OR " +
            "f.response LIKE %:keyword% OR " +
            "f.customer.name LIKE %:keyword% OR " +
            "f.customer.email LIKE %:keyword%")
    Page<Feedback> searchFeedbacks(@Param("keyword") String keyword, Pageable pageable);

    List<Feedback> findTop5ByOrderByCreatedAtDesc();
}
