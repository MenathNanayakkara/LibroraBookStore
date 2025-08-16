package com.librorabookstore.service;

import com.librorabookstore.model.Order;
import com.librorabookstore.model.OrderItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface OrderService {

    Order createOrder(Order order, List<OrderItem> orderItems);

    Order updateOrderStatus(Long id, Order.Status status);

    void deleteOrder(Long id);

    void deleteOrderByAdmin(Long id);

    Order getOrderById(Long id);

    List<Order> getAllOrders();

    List<Order> getAllOrdersWithOrderItems();

    Page<Order> getOrdersPaginated(Pageable pageable);

    Page<Order> getCustomerOrders(Long customerId, Pageable pageable);

    Page<Order> getOrdersByStatus(Order.Status status, Pageable pageable);

    Page<Order> searchOrders(String keyword, Pageable pageable);

    List<Order> getOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    long getOrdersCountByStatus(Order.Status status);

    // Additional methods for REST API
    List<Order> getOrdersByCustomer(Long customerId);

    List<Order> getOrdersByCustomerWithOrderItems(Long customerId);

    Order getOrderByIdWithOrderItems(Long id);

    List<Order> getOrdersByStatus(String status);

    Page<Order> getOrdersByFilters(String status, String paymentStatus, Pageable pageable);

    Order saveOrder(Order order);

    Order updateOrder(Long id, Order order);

    Order updatePaymentStatus(Long id, String paymentStatus);

    Order updateOrderPaymentStatus(Long id, Order.PaymentStatus paymentStatus);

    long getOrderCount();

    Map<String, Object> getRevenueStats();
}
