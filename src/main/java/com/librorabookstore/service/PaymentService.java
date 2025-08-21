package com.librorabookstore.service;

import com.librorabookstore.model.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface PaymentService {

    // Create payment
    Payment createPayment(Payment payment);

    // Get payment by ID
    Optional<Payment> getPaymentById(Long id);

    // Get all payments
    List<Payment> getAllPayments();

    // Get payments with pagination
    Page<Payment> getAllPayments(Pageable pageable);

    // Get payments by customer ID
    List<Payment> getPaymentsByCustomerId(Long customerId);

    // Get payments by customer ID with pagination
    Page<Payment> getPaymentsByCustomerId(Long customerId, Pageable pageable);

    // Get payments by order ID
    List<Payment> getPaymentsByOrderId(Long orderId);

    // Get payments by status
    List<Payment> getPaymentsByStatus(Payment.Status status);

    // Get payments by status with pagination
    Page<Payment> getPaymentsByStatus(Payment.Status status, Pageable pageable);

    // Get pending payments for admin approval
    List<Payment> getPendingPayments();

    // Update payment status (admin approval)
    Payment updatePaymentStatus(Long paymentId, Payment.Status status, String adminNotes, Long adminId, String adminName);

    // Update payment
    Payment updatePayment(Payment payment);

    // Delete payment
    void deletePayment(Long id);

    // Get payment statistics
    Map<String, Object> getPaymentStatistics();

    // Get recent payments
    List<Payment> getRecentPayments(int limit);

    // Search payments by reference
    List<Payment> searchPaymentsByReference(String reference);

    // Get payments by date range
    List<Payment> getPaymentsByDateRange(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
}
