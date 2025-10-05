package com.librorabookstore.controller;

import com.librorabookstore.model.Payment;
import com.librorabookstore.model.Order;
import com.librorabookstore.service.PaymentService;
import com.librorabookstore.service.OrderService;
import com.librorabookstore.service.CustomerService;
import com.librorabookstore.service.UserService;
import com.librorabookstore.model.Customer;
import com.librorabookstore.model.User;
import com.librorabookstore.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://127.0.0.1:5173", "http://127.0.0.1:5174"}, allowCredentials = "true")
public class PaymentRestController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private UserService userService;

    @Autowired
    private CustomerRepository customerRepository;

    // Get all payments (admin only)
    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    // Get payments with pagination (admin only)
    @GetMapping("/paginated")
    public ResponseEntity<Page<Payment>> getPaymentsPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String keyword) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Payment> result;
        if (keyword != null && !keyword.isEmpty()) {
            List<Payment> searchResults = paymentService.searchPaymentsByReference(keyword);
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), searchResults.size());
            List<Payment> paginatedResults = searchResults.subList(start, end);
            result = new org.springframework.data.domain.PageImpl<>(paginatedResults, pageable, searchResults.size());
        } else {
            result = paymentService.getAllPayments(pageable);
        }

        return ResponseEntity.ok(result);
    }

    // Get payment by ID
    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(@PathVariable Long id) {
        return paymentService.getPaymentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Get payments by customer ID
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Payment>> getPaymentsByCustomerId(@PathVariable Long customerId) {
        List<Payment> payments = paymentService.getPaymentsByCustomerId(customerId);
        return ResponseEntity.ok(payments);
    }

    // Get payments by user ID (for frontend)
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Payment>> getPaymentsByUserId(@PathVariable Long userId) {
        try {
            // First find the customer associated with this user ID
            Customer customer = customerService.getCustomerByUserId(userId).orElse(null);
            if (customer == null) {
                return ResponseEntity.ok(List.of()); // Return empty list if no customer found
            }

            // Get payments for this customer
            List<Payment> payments = paymentService.getPaymentsByCustomerId(customer.getId());
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(List.of());
        }
    }

    // Get payment statistics (admin only)
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getPaymentStats() {
        Map<String, Object> stats = paymentService.getPaymentStatistics();
        return ResponseEntity.ok(stats);
    }

    // Get pending payments (admin only)
    @GetMapping("/pending")
    public ResponseEntity<List<Payment>> getPendingPayments() {
        List<Payment> payments = paymentService.getPendingPayments();
        return ResponseEntity.ok(payments);
    }

    // Create payment (customer)
    @PostMapping
    public ResponseEntity<?> createPayment(@RequestBody Payment payment,
                                          @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            // Map user ID to customer ID
            Optional<Customer> customerOpt = customerService.getCustomerByUserId(payment.getCustomerId());
            Customer customer;

            if (customerOpt.isEmpty()) {
                // If no customer record exists, create one on-the-fly
                // First get the user to extract details
                Optional<User> userOpt = userService.findUserById(payment.getCustomerId());
                if (userOpt.isEmpty()) {
                    Map<String, String> errorResponse = new HashMap<>();
                    errorResponse.put("error", "User not found with ID: " + payment.getCustomerId());
                    return ResponseEntity.badRequest().body(errorResponse);
                }

                User user = userOpt.get();

                // Create customer record linked to the user
                customer = new Customer();
                customer.setName(user.getUsername());
                customer.setEmail(user.getEmail());
                customer.setPassword("defaultPassword123"); // Default password to satisfy validation
                customer.setPhone("123456789" + user.getId()); // Unique phone based on user ID
                customer.setAddress("Address not provided"); // Default address
                customer.setUser(user);

                customer = customerRepository.save(customer);
            } else {
                customer = customerOpt.get();
            }

            payment.setCustomerId(customer.getId());
            payment.setCustomerName(customer.getName());
            payment.setStatus(Payment.Status.PENDING);

            Payment created = paymentService.createPayment(payment);

            // Update order payment status from UNPAID to PENDING when payment reference is submitted
            if (payment.getOrderId() != null) {
                orderService.updateOrderPaymentStatus(payment.getOrderId(), Order.PaymentStatus.PENDING);
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            String errorMessage = e.getMessage();

            // Handle duplicate payment reference error specifically
            if (errorMessage != null && errorMessage.contains("already exists")) {
                errorResponse.put("error", "Payment reference number already exists. Please use a different reference number.");
                errorResponse.put("code", "DUPLICATE_REFERENCE");
            } else {
                errorResponse.put("error", errorMessage);
            }

            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    // Update payment status (admin only)
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updatePaymentStatus(@PathVariable Long id,
                                                @RequestBody Map<String, String> requestBody,
                                                @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            String status = requestBody.get("status");
            String adminNotes = requestBody.get("adminNotes");
            String adminId = requestBody.get("adminId");
            String adminName = requestBody.get("adminName");

            if (status == null || !isValidStatus(status)) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "Invalid status. Must be PENDING, APPROVED, or REJECTED");
                return ResponseEntity.badRequest().body(errorResponse);
            }

            Payment.Status statusEnum = Payment.Status.valueOf(status);
            Long adminIdLong = adminId != null ? Long.parseLong(adminId) : null;
            Payment updated = paymentService.updatePaymentStatus(id, statusEnum, adminNotes, adminIdLong, adminName);
            if (updated == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    // Delete payment (admin only - rejected payments only)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePayment(@PathVariable Long id,
                                            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            // First check if payment exists and is rejected
            Optional<Payment> paymentOpt = paymentService.getPaymentById(id);
            if (paymentOpt.isEmpty()) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "Payment not found with id: " + id);
                return ResponseEntity.badRequest().body(errorResponse);
            }

            Payment payment = paymentOpt.get();
            if (payment.getStatus() != Payment.Status.REJECTED) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "Only rejected payments can be deleted. Current status: " + payment.getStatus());
                return ResponseEntity.badRequest().body(errorResponse);
            }

            paymentService.deletePayment(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    private boolean isValidStatus(String status) {
        return "PENDING".equals(status) || "APPROVED".equals(status) || "REJECTED".equals(status);
    }
}
