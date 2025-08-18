package com.librorabookstore.controller;

import com.librorabookstore.model.Order;
import com.librorabookstore.model.OrderItem;
import com.librorabookstore.model.Book;
import com.librorabookstore.model.Customer;
import com.librorabookstore.model.User;
import com.librorabookstore.repository.CustomerRepository;
import com.librorabookstore.service.OrderService;
import com.librorabookstore.service.CustomerService;
import com.librorabookstore.service.BookService;
import com.librorabookstore.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"}, allowCredentials = "true")
public class OrderRestController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private BookService bookService;

    @Autowired
    private UserService userService;

    @Autowired
    private CustomerRepository customerRepository;

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrdersWithOrderItems());
    }

    @GetMapping("/paginated")
    public ResponseEntity<Page<Order>> getOrdersPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String paymentStatus) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("orderDate").descending());
        Page<Order> result;

        keyword = keyword.trim();

        if (!keyword.isEmpty()) {
            result = orderService.searchOrders(keyword, pageable);
        } else if (status != null || paymentStatus != null) {
            result = orderService.getOrdersByFilters(status, paymentStatus, pageable);
        } else {
            result = orderService.getOrdersPaginated(pageable);
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        Order order = orderService.getOrderByIdWithOrderItems(id);
        if (order != null) {
            return ResponseEntity.ok(order);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Order>> getOrdersByCustomer(@PathVariable Long customerId) {
        List<Order> orders = orderService.getOrdersByCustomerWithOrderItems(customerId);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getOrdersByUserId(@PathVariable Long userId) {
        try {
            // First find the customer associated with this user ID
            Customer customer = customerService.getCustomerByUserId(userId).orElse(null);
            if (customer == null) {
                return ResponseEntity.ok(List.of()); // Return empty list if no customer found
            }

            // Get orders for this customer with order items
            List<Order> orders = orderService.getOrdersByCustomerWithOrderItems(customer.getId());
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(List.of());
        }
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Order>> getOrdersByStatus(@PathVariable String status) {
        List<Order> orders = orderService.getOrdersByStatus(status);
        return ResponseEntity.ok(orders);
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@Valid @RequestBody Order order) {
        try {
            Order created = orderService.saveOrder(order);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/from-cart")
    public ResponseEntity<?> createOrderFromCart(@RequestBody Map<String, Object> cartData) {
        try {
            Long userId = Long.valueOf(cartData.get("customerId").toString());
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> items = (List<Map<String, Object>>) cartData.get("items");

            // First find the customer associated with this user ID
            Customer customer = customerService.getCustomerByUserId(userId).orElse(null);

            // If no customer exists, create one from the user data
            if (customer == null) {
                // Get user details to create customer
                User user = userService.findUserById(userId)
                        .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

                // Create a new customer record linked to this user
                customer = new Customer();
                customer.setName(user.getUsername()); // Use username as name initially
                customer.setEmail(user.getEmail());
                customer.setPassword(user.getPassword()); // This will be encoded by the service
                customer.setAddress("123 Main Street, City, State 12345"); // Valid default address
                customer.setPhone(String.format("%010d", Math.abs(userId.intValue() % 10000000000L))); // Generate valid 10-digit phone number
                customer.setUser(user); // Link to the user

                // Save the customer directly to repository to avoid email conflict check
                customer = customerRepository.save(customer);
            }

            // Create order items from cart data
            List<OrderItem> orderItems = new ArrayList<>();
            BigDecimal totalAmount = BigDecimal.ZERO;

            for (Map<String, Object> item : items) {
                Long bookId = Long.valueOf(item.get("bookId").toString());
                Integer quantity = Integer.valueOf(item.get("quantity").toString());

                // Get book details
                Book book = bookService.getBookById(bookId);
                if (book == null) {
                    return ResponseEntity.badRequest().body(Map.of("error", "Book not found with id: " + bookId));
                }

                // Check stock availability
                if (book.getStock() < quantity) {
                    return ResponseEntity.badRequest().body(Map.of("error", "Insufficient stock for book: " + book.getTitle()));
                }

                OrderItem orderItem = new OrderItem(book, quantity, book.getPrice());
                orderItems.add(orderItem);
                totalAmount = totalAmount.add(orderItem.getSubtotal());
            }

            // Create order
            Order order = new Order(customer, totalAmount);
            // Set payment status to UNPAID when customer proceeds to pay
            order.setPaymentStatus(Order.PaymentStatus.UNPAID);
            Order savedOrder = orderService.createOrder(order, orderItems);

            return ResponseEntity.status(HttpStatus.CREATED).body(savedOrder);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateOrder(@PathVariable Long id, @Valid @RequestBody Order order) {
        try {
            Order updated = orderService.updateOrder(id, order);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            Order.Status orderStatus = Order.Status.valueOf(status.toUpperCase());
            Order updated = orderService.updateOrderStatus(id, orderStatus);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid status: " + status));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}/payment-status")
    public ResponseEntity<?> updatePaymentStatus(@PathVariable Long id, @RequestParam String paymentStatus) {
        try {
            Order updated = orderService.updatePaymentStatus(id, paymentStatus);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrderByAdmin(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> getOrderCount() {
        long count = orderService.getOrderCount();
        return ResponseEntity.ok(Map.of("count", count));
    }

    @GetMapping("/revenue")
    public ResponseEntity<Map<String, Object>> getRevenue() {
        Map<String, Object> revenue = orderService.getRevenueStats();
        return ResponseEntity.ok(revenue);
    }
}
