package com.librorabookstore.repository;

import com.librorabookstore.model.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // Find payments by customer ID
    List<Payment> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    Page<Payment> findByCustomerIdOrderByCreatedAtDesc(Long customerId, Pageable pageable);

    // Find payments by order ID
    List<Payment> findByOrderId(Long orderId);

    // Find payments by status
    List<Payment> findByStatusOrderByCreatedAtDesc(Payment.Status status);

    Page<Payment> findByStatusOrderByCreatedAtDesc(Payment.Status status, Pageable pageable);

    // Find pending payments for admin approval
    List<Payment> findByStatusOrderByCreatedAtAsc(Payment.Status status);

    // Find payments by date range
    @Query("SELECT p FROM Payment p WHERE p.paymentDate BETWEEN :startDate AND :endDate ORDER BY p.createdAt DESC")
    List<Payment> findByPaymentDateBetween(@Param("startDate") LocalDateTime startDate,
                                           @Param("endDate") LocalDateTime endDate);

    // Find payments by customer and status
    List<Payment> findByCustomerIdAndStatusOrderByCreatedAtDesc(Long customerId, Payment.Status status);

    // Count payments by status
    long countByStatus(Payment.Status status);

    // Find payments by payment reference
    List<Payment> findByPaymentReferenceContainingIgnoreCase(String paymentReference);

    // Check if payment reference exists (exact match)
    boolean existsByPaymentReference(String paymentReference);

    // Find payments by approved admin
    List<Payment> findByApprovedByOrderByApprovedAtDesc(Long approvedBy);

    // Get payment statistics

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = 'APPROVED'")
    Double getTotalApprovedAmount();

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = 'PENDING'")
    Double getTotalPendingAmount();

    // Find recent payments for dashboard
    @Query("SELECT p FROM Payment p ORDER BY p.createdAt DESC")
    Page<Payment> findRecentPayments(Pageable pageable);
}
