package com.librorabookstore.controller;

import com.librorabookstore.model.Payment;
import com.librorabookstore.service.PaymentService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/payments")
@CrossOrigin(origins = "http://localhost:5173")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    // Show payment form for a specific order
    @GetMapping("/create")
    public String showPaymentForm(@RequestParam Long orderId,
                                  @RequestParam BigDecimal amount,
                                  HttpSession session,
                                  Model model) {
        Long customerId = (Long) session.getAttribute("customerId");
        if (customerId == null) {
            return "redirect:/auth/login";
        }

        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setCustomerId(customerId);
        payment.setAmount(amount);

        model.addAttribute("payment", payment);
        model.addAttribute("orderId", orderId);
        model.addAttribute("amount", amount);

        return "payment/create";
    }

    // Process payment submission
    @PostMapping("/create")
    public String createPayment(@Valid @ModelAttribute("payment") Payment payment,
                               BindingResult result,
                               HttpSession session,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        Long customerId = (Long) session.getAttribute("customerId");
        if (customerId == null) {
            return "redirect:/auth/login";
        }

        if (result.hasErrors()) {
            model.addAttribute("orderId", payment.getOrderId());
            model.addAttribute("amount", payment.getAmount());
            return "payment/create";
        }

        try {
            payment.setCustomerId(customerId);
            payment.setStatus(Payment.Status.PENDING);

            Payment savedPayment = paymentService.createPayment(payment);

            redirectAttributes.addFlashAttribute("successMessage",
                "Payment reference submitted successfully! Reference: " + savedPayment.getPaymentReference());
            return "redirect:/payments/history";
        } catch (Exception e) {
            model.addAttribute("orderId", payment.getOrderId());
            model.addAttribute("amount", payment.getAmount());

            // Handle duplicate payment reference error specifically
            String errorMessage = e.getMessage();
            if (errorMessage != null && errorMessage.contains("already exists")) {
                model.addAttribute("errorMessage", "Payment reference number already exists. Please use a different reference number.");
            } else {
                model.addAttribute("errorMessage", "Failed to submit payment: " + errorMessage);
            }

            return "payment/create";
        }
    }

    // View payment history for customer
    @GetMapping("/history")
    public String viewPaymentHistory(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     HttpSession session,
                                     Model model) {
        Long customerId = (Long) session.getAttribute("customerId");
        if (customerId == null) {
            return "redirect:/auth/login";
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Payment> paymentsPage = paymentService.getPaymentsByCustomerId(customerId, pageable);

        model.addAttribute("payments", paymentsPage.getContent());
        model.addAttribute("currentPage", paymentsPage.getNumber());
        model.addAttribute("totalPages", paymentsPage.getTotalPages());
        model.addAttribute("totalItems", paymentsPage.getTotalElements());
        model.addAttribute("pageSize", size);

        return "payment/history";
    }

    // View payment details
    @GetMapping("/{id}")
    public String viewPaymentDetails(@PathVariable Long id,
                                     HttpSession session,
                                     Model model,
                                     RedirectAttributes redirectAttributes) {
        Long customerId = (Long) session.getAttribute("customerId");
        if (customerId == null) {
            return "redirect:/auth/login";
        }

        Optional<Payment> paymentOpt = paymentService.getPaymentById(id);
        if (paymentOpt.isPresent()) {
            Payment payment = paymentOpt.get();

            // Check if customer owns this payment
            if (!payment.getCustomerId().equals(customerId)) {
                redirectAttributes.addFlashAttribute("errorMessage", "Access denied");
                return "redirect:/payments/history";
            }

            model.addAttribute("payment", payment);
            return "payment/details";
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Payment not found");
            return "redirect:/payments/history";
        }
    }

    // API endpoint to get all payments (for admin)
    @GetMapping("/api/payments")
    @ResponseBody
    public ResponseEntity<List<Payment>> getAllPaymentsForAdmin(HttpSession session) {
        try {
            // Temporarily disable authentication for testing
            // Long adminId = (Long) session.getAttribute("adminId");
            // if (adminId == null) {
            //     return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
            // }

            List<Payment> payments = paymentService.getAllPayments();
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            e.printStackTrace(); // Add logging for debugging
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    // API endpoint for payment statistics (for admin dashboard)
    @GetMapping("/api/statistics")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getPaymentStatistics() {
        try {
            Map<String, Object> stats = paymentService.getPaymentStatistics();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to retrieve payment statistics");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // API endpoint to get recent payments (for admin dashboard)
    @GetMapping("/api/recent")
    @ResponseBody
    public ResponseEntity<List<Payment>> getRecentPayments(@RequestParam(defaultValue = "5") int limit) {
        try {
            List<Payment> payments = paymentService.getRecentPayments(limit);
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    // API endpoint to get pending payments (for admin)
    @GetMapping("/api/pending")
    @ResponseBody
    public ResponseEntity<List<Payment>> getPendingPayments() {
        try {
            List<Payment> payments = paymentService.getPendingPayments();
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    // API endpoint to update payment status (admin only)
    @PostMapping("/api/{id}/status")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updatePaymentStatus(@PathVariable Long id,
                                                                   @RequestBody Map<String, String> requestBody,
                                                                   HttpSession session) {
        try {
            // Temporarily disable authentication for testing
            // Long adminId = (Long) session.getAttribute("adminId");
            // String adminName = (String) session.getAttribute("adminName");

            // if (adminId == null) {
            //     Map<String, Object> error = new HashMap<>();
            //     error.put("error", "Admin authentication required");
            //     return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            // }

            String status = requestBody.get("status");
            String adminNotes = requestBody.get("adminNotes");

            Payment.Status paymentStatus = Payment.Status.valueOf(status.toUpperCase());
            Payment updatedPayment = paymentService.updatePaymentStatus(id, paymentStatus, adminNotes, 1L, "Test Admin");

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("payment", updatedPayment);
            response.put("approvedByName", "Test Admin");
            response.put("message", "Payment status updated successfully");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace(); // Add logging for debugging
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to update payment status: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // Helper method to get logged in customer ID
    private Long getLoggedInCustomerId(HttpSession session) {
        Long customerId = (Long) session.getAttribute("customerId");
        if (customerId == null) {
            throw new RuntimeException("Customer not logged in");
        }
        return customerId;
    }
}
