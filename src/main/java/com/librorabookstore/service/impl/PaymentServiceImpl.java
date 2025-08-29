package com.librorabookstore.service.impl;

import com.librorabookstore.model.Payment;
import com.librorabookstore.model.Order;
import com.librorabookstore.model.AuditLog;
import com.librorabookstore.repository.PaymentRepository;
import com.librorabookstore.repository.OrderRepository;
import com.librorabookstore.service.PaymentService;
import com.librorabookstore.service.OrderService;
import com.librorabookstore.service.AuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderService orderService;

    @Autowired
    private AuditService auditService;

    @Override
    public Payment createPayment(Payment payment) {
        // Check if payment reference already exists
        if (payment.getPaymentReference() != null &&
            paymentRepository.existsByPaymentReference(payment.getPaymentReference())) {
            throw new RuntimeException("Payment reference '" + payment.getPaymentReference() + "' already exists. Please use a different reference number.");
        }

        if (payment.getCreatedAt() == null) {
            payment.setCreatedAt(LocalDateTime.now());
        }
        payment.setUpdatedAt(LocalDateTime.now());
        return paymentRepository.save(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Payment> getPaymentById(Long id) {
        return paymentRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Payment> getAllPayments(Pageable pageable) {
        return paymentRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByCustomerId(Long customerId) {
        return paymentRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Payment> getPaymentsByCustomerId(Long customerId, Pageable pageable) {
        return paymentRepository.findByCustomerIdOrderByCreatedAtDesc(customerId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByStatus(Payment.Status status) {
        return paymentRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Payment> getPaymentsByStatus(Payment.Status status, Pageable pageable) {
        return paymentRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> getPendingPayments() {
        return paymentRepository.findByStatusOrderByCreatedAtAsc(Payment.Status.PENDING);
    }

    @Override
    public Payment updatePaymentStatus(Long paymentId, Payment.Status status, String adminNotes, Long adminId, String adminName) {
        Optional<Payment> paymentOpt = paymentRepository.findById(paymentId);
        if (paymentOpt.isPresent()) {
            Payment payment = paymentOpt.get();
            Payment.Status oldStatus = payment.getStatus();

            // Update payment status
            payment.setStatus(status);
            payment.setAdminNotes(adminNotes);
            payment.setApprovedBy(adminId);
            payment.setApprovedByName(adminName);
            payment.setApprovedAt(LocalDateTime.now());
            payment.setUpdatedAt(LocalDateTime.now());

            Payment updatedPayment = paymentRepository.save(payment);

            // Update corresponding order's payment status (separate transaction to avoid rollback)
            updateOrderPaymentStatusAsync(paymentId, payment.getOrderId(), status, adminNotes, adminId, adminName, payment.getCustomerName(), oldStatus);

            return updatedPayment;
        }
        throw new RuntimeException("Payment not found with id: " + paymentId);
    }

    private void updateOrderPaymentStatusAsync(Long paymentId, Long orderId, Payment.Status status, String adminNotes, Long adminId, String adminName, String customerName, Payment.Status oldPaymentStatus) {
        // This method runs in a separate context to avoid transaction rollback
        try {
            Optional<Order> orderOpt = orderRepository.findById(orderId);
            if (orderOpt.isPresent()) {
                Order order = orderOpt.get();
                Order.PaymentStatus oldOrderPaymentStatus = order.getPaymentStatus();
                Order.PaymentStatus newOrderPaymentStatus;

                // Map payment status to order payment status
                switch (status) {
                    case APPROVED:
                        newOrderPaymentStatus = Order.PaymentStatus.PAID;
                        break;
                    case REJECTED:
                        newOrderPaymentStatus = Order.PaymentStatus.PENDING; // Keep as pending for retry
                        break;
                    default:
                        newOrderPaymentStatus = Order.PaymentStatus.PENDING;
                        break;
                }

                order.setPaymentStatus(newOrderPaymentStatus);
                orderRepository.save(order);

                // Log the payment status update action
                Map<String, String> oldValues = new HashMap<>();
                oldValues.put("paymentStatus", oldPaymentStatus.toString());
                oldValues.put("orderPaymentStatus", oldOrderPaymentStatus.toString());

                Map<String, String> newValues = new HashMap<>();
                newValues.put("paymentStatus", status.toString());
                newValues.put("orderPaymentStatus", newOrderPaymentStatus.toString());

                auditService.logAdminActionWithValues(
                    AuditLog.ActionType.UPDATE,
                    "payment",
                    paymentId,
                    "Payment #" + paymentId + " for Order #" + order.getId(),
                    oldValues,
                    newValues,
                    "Payment #" + paymentId + " status changed from " + oldPaymentStatus + " to " + status +
                    " for Order #" + order.getId() + " (Customer: " + customerName + "). " +
                    (adminNotes != null ? "Admin notes: " + adminNotes : ""),
                    adminId != null ? adminId : 1L,
                    adminName != null ? adminName : "System Admin"
                );
            } else {
                System.err.println("Order not found with ID: " + orderId + " for payment " + paymentId);
            }
        } catch (Exception e) {
            // Log error but don't fail the payment update
            System.err.println("Error updating order payment status for payment " + paymentId + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public Payment updatePayment(Payment payment) {
        payment.setUpdatedAt(LocalDateTime.now());
        return paymentRepository.save(payment);
    }

    @Override
    public void deletePayment(Long id) {
        if (paymentRepository.existsById(id)) {
            paymentRepository.deleteById(id);
        } else {
            throw new RuntimeException("Payment not found with id: " + id);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getPaymentStatistics() {
        Map<String, Object> stats = new HashMap<>();

        long pendingCount = paymentRepository.countByStatus(Payment.Status.PENDING);
        long approvedCount = paymentRepository.countByStatus(Payment.Status.APPROVED);
        long rejectedCount = paymentRepository.countByStatus(Payment.Status.REJECTED);

        Double totalApprovedAmount = paymentRepository.getTotalApprovedAmount();
        Double totalPendingAmount = paymentRepository.getTotalPendingAmount();

        stats.put("pendingCount", pendingCount);
        stats.put("approvedCount", approvedCount);
        stats.put("rejectedCount", rejectedCount);
        stats.put("totalApprovedAmount", totalApprovedAmount != null ? totalApprovedAmount : 0.0);
        stats.put("totalPendingAmount", totalPendingAmount != null ? totalPendingAmount : 0.0);
        stats.put("totalCount", pendingCount + approvedCount + rejectedCount);

        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> getRecentPayments(int limit) {
        return paymentRepository.findRecentPayments(org.springframework.data.domain.PageRequest.of(0, limit)).getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> searchPaymentsByReference(String reference) {
        return paymentRepository.findByPaymentReferenceContainingIgnoreCase(reference);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return paymentRepository.findByPaymentDateBetween(startDate, endDate);
    }
}
