package com.librorabookstore.service.impl;

import com.librorabookstore.model.*;
import com.librorabookstore.repository.OrderRepository;
import com.librorabookstore.repository.OrderItemRepository;
import com.librorabookstore.repository.CustomerRepository;
import com.librorabookstore.repository.BookRepository;
import com.librorabookstore.service.AuditService;
import com.librorabookstore.service.OrderService;
import com.librorabookstore.service.PromotionApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuditService auditService;

    @Autowired
    private PromotionApplicationService promotionApplicationService;

    @Override
    public Order createOrder(Order order, List<OrderItem> orderItems) {
        // Validate customer exists
        Customer customer = customerRepository.findById(order.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // Validate books and calculate original total
        BigDecimal originalTotalAmount = BigDecimal.ZERO;
        Map<Long, Integer> bookQuantities = new HashMap<>();
        Map<Long, BigDecimal> bookPrices = new HashMap<>();
        List<Long> bookIds = new ArrayList<>();

        for (OrderItem item : orderItems) {
            Book book = bookRepository.findById(item.getBook().getId())
                    .orElseThrow(() -> new RuntimeException("Book not found with id: " + item.getBook().getId()));

            // Check stock availability
            if (book.getStock() < item.getQuantity()) {
                throw new RuntimeException("Insufficient stock for book: " + book.getTitle());
            }

            // Set original price and store for discount calculation
            item.setOriginalPrice(book.getPrice());
            item.setPrice(book.getPrice());

            bookQuantities.put(book.getId(), item.getQuantity());
            bookPrices.put(book.getId(), book.getPrice());
            bookIds.add(book.getId());

            originalTotalAmount = originalTotalAmount.add(item.getSubtotal());
        }

        // Calculate discounts using promotion service
        BigDecimal totalDiscountAmount = promotionApplicationService.calculateTotalDiscount(bookQuantities, bookPrices);
        List<Promotion> applicablePromotions = promotionApplicationService.findApplicablePromotions(bookIds);

        // Apply discounts to order items
        for (OrderItem item : orderItems) {
            Promotion bestPromotion = promotionApplicationService.getBestPromotionForBook(item.getBook().getId(), applicablePromotions);

            if (bestPromotion != null) {
                // Calculate discount for this item
                BigDecimal itemDiscountAmount = item.getOriginalPrice().multiply(bestPromotion.getDiscountPercent().divide(new BigDecimal("100")));
                BigDecimal discountedPrice = item.getOriginalPrice().subtract(itemDiscountAmount);

                item.setDiscountAmount(itemDiscountAmount);
                item.setPrice(discountedPrice);
                item.setAppliedPromotionId(bestPromotion.getId());
                item.setDiscountPercentage(bestPromotion.getDiscountPercent());
            }
        }

        // Calculate final total after discounts
        BigDecimal finalTotalAmount = originalTotalAmount.subtract(totalDiscountAmount);

        // Store promotion IDs as JSON string
        String appliedPromotionIds = applicablePromotions.stream()
                .map(p -> p.getId().toString())
                .collect(Collectors.joining(",", "[", "]"));

        order.setCustomerName(customer.getName());
        order.setOriginalTotalAmount(originalTotalAmount);
        order.setTotalDiscountAmount(totalDiscountAmount);
        order.setTotalAmount(finalTotalAmount);
        order.setAppliedPromotionIds(appliedPromotionIds);
        order.setOrderDate(LocalDateTime.now());

        // Save order
        Order savedOrder = orderRepository.save(order);

        // Save order items and update book stock
        for (OrderItem item : orderItems) {
            item.setOrder(savedOrder);
            orderItemRepository.save(item);

            // Update book stock
            Book book = bookRepository.findById(item.getBook().getId())
                    .orElseThrow(() -> new RuntimeException("Book not found for stock update: " + item.getBook().getId()));
            book.setStock(book.getStock() - item.getQuantity());
            bookRepository.save(book);
        }

        // Log the order creation action (customer action)
        auditService.logCustomerAction(AuditLog.ActionType.CREATE, "order", savedOrder.getId(),
                                      "Order #" + savedOrder.getId(),
                                      "Customer " + customer.getName() + " placed order #" + savedOrder.getId() + " for $" + savedOrder.getTotalAmount(),
                                      savedOrder.getCustomerId(), customer.getName());

        return savedOrder;
    }

    @Override
    public Order updateOrderStatus(Long id, Order.Status status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));

        // Prevent changing status of cancelled orders
        if (order.getStatus() == Order.Status.CANCELLED && status != Order.Status.CANCELLED) {
            throw new RuntimeException("Cannot change status of a cancelled order");
        }

        Order.Status oldStatus = order.getStatus();
        order.setStatus(status);
        Order updatedOrder = orderRepository.save(order);

        // Log the order status update action (admin action)
        // Use system user ID 1 for API-triggered updates
        auditService.logAction(AuditLog.UserType.ADMIN, 1L, "System",
                             AuditLog.ActionType.UPDATE, "order", updatedOrder.getId(),
                             "Order #" + updatedOrder.getId(),
                             null, null,
                             "Order #" + updatedOrder.getId() + " status changed from " + oldStatus + " to " + status + " for customer " + updatedOrder.getCustomerName());

        // Return the order with order items to avoid Hibernate proxy issues
        return orderRepository.findByIdWithOrderItems(updatedOrder.getId());
    }

    @Override
    public void deleteOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));

        // Only allow deletion of placed orders
        if (order.getStatus() != Order.Status.PLACED) {
            throw new RuntimeException("Only placed orders can be deleted");
        }

        // Log the order deletion action before deleting
        auditService.logCustomerAction(AuditLog.ActionType.DELETE, "order", order.getId(),
                                      "Order #" + order.getId(),
                                      "Customer " + order.getCustomerName() + " deleted order #" + order.getId(),
                                      order.getCustomerId(), order.getCustomerName());

        // Restore book stock
        for (OrderItem item : order.getOrderItems()) {
            Book book = bookRepository.findById(item.getBook().getId()).get();
            book.setStock(book.getStock() + item.getQuantity());
            bookRepository.save(book);
        }

        orderRepository.delete(order);
    }

    @Override
    public void deleteOrderByAdmin(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));

        // Admins can only delete cancelled orders
        if (order.getStatus() != Order.Status.CANCELLED) {
            throw new RuntimeException("Admins can only delete cancelled orders");
        }

        // Log the order deletion action as admin action
        auditService.logAction(AuditLog.UserType.ADMIN, 1L, "Admin",
                             AuditLog.ActionType.DELETE, "order", order.getId(),
                             "Order #" + order.getId(),
                             null, null,
                             "Admin deleted cancelled order #" + order.getId() + " for customer " + order.getCustomerName());

        // No need to restore book stock for cancelled orders as they were never processed

        orderRepository.delete(order);
    }

    @Override
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
    }

    @Override
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Override
    public List<Order> getAllOrdersWithOrderItems() {
        return orderRepository.findAllWithOrderItems();
    }

    @Override
    public Page<Order> getOrdersPaginated(Pageable pageable) {
        return orderRepository.findAll(pageable);
    }

    @Override
    public Page<Order> getCustomerOrders(Long customerId, Pageable pageable) {
        return orderRepository.findByCustomerId(customerId, pageable);
    }

    @Override
    public Page<Order> getOrdersByStatus(Order.Status status, Pageable pageable) {
        return orderRepository.findByStatus(status, pageable);
    }

    @Override
    public Page<Order> searchOrders(String keyword, Pageable pageable) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return orderRepository.findAll(pageable);
        }
        return orderRepository.searchOrders(keyword.trim(), pageable);
    }

    @Override
    public List<Order> getOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.findByOrderDateBetween(startDate, endDate);
    }

    @Override
    public long getOrdersCountByStatus(Order.Status status) {
        return orderRepository.countByStatus(status);
    }

    // Additional methods for REST API
    @Override
    public List<Order> getOrdersByCustomer(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    @Override
    public List<Order> getOrdersByCustomerWithOrderItems(Long customerId) {
        return orderRepository.findByCustomerIdWithOrderItems(customerId);
    }

    @Override
    public Order getOrderByIdWithOrderItems(Long id) {
        return orderRepository.findByIdWithOrderItems(id);
    }

    @Override
    public List<Order> getOrdersByStatus(String status) {
        try {
            Order.Status orderStatus = Order.Status.valueOf(status.toUpperCase());
            return orderRepository.findByStatus(orderStatus);
        } catch (IllegalArgumentException e) {
            return List.of();
        }
    }

    @Override
    public Page<Order> getOrdersByFilters(String status, String paymentStatus, Pageable pageable) {
        return orderRepository.findByFilters(status, paymentStatus, pageable);
    }

    @Override
    public Order saveOrder(Order order) {
        return orderRepository.save(order);
    }

    @Override
    public Order updateOrder(Long id, Order order) {
        Order existingOrder = getOrderById(id);
        if (existingOrder != null) {
            order.setId(id);
            order.setOrderDate(existingOrder.getOrderDate());
            return orderRepository.save(order);
        }
        throw new RuntimeException("Order not found with id: " + id);
    }

    @Override
    public Order updatePaymentStatus(Long id, String paymentStatus) {
        Order order = getOrderById(id);
        if (order != null) {
            try {
                order.setPaymentStatus(Order.PaymentStatus.valueOf(paymentStatus.toUpperCase()));
                return orderRepository.save(order);
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid payment status: " + paymentStatus);
            }
        }
        throw new RuntimeException("Order not found with id: " + id);
    }

    @Override
    public Order updateOrderPaymentStatus(Long id, Order.PaymentStatus paymentStatus) {
        Order order = getOrderById(id);
        if (order != null) {
            order.setPaymentStatus(paymentStatus);
            return orderRepository.save(order);
        }
        throw new RuntimeException("Order not found with id: " + id);
    }

    @Override
    public long getOrderCount() {
        return orderRepository.count();
    }

    @Override
    public Map<String, Object> getRevenueStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRevenue", orderRepository.getTotalRevenue() != null ? orderRepository.getTotalRevenue() : 0.0);
        stats.put("completedOrders", orderRepository.getCompletedOrdersCount() != null ? orderRepository.getCompletedOrdersCount() : 0);
        stats.put("totalOrders", orderRepository.count());
        stats.put("pendingOrders", orderRepository.countByStatus(Order.Status.PLACED));
        stats.put("processingOrders", orderRepository.countByStatus(Order.Status.PROCESSING));
        stats.put("readyOrders", orderRepository.countByStatus(Order.Status.READY));
        stats.put("deliveredOrders", orderRepository.countByStatus(Order.Status.DELIVERED));
        stats.put("cancelledOrders", orderRepository.countByStatus(Order.Status.CANCELLED));
        return stats;
    }
}
