package com.librorabookstore.controller;

import com.librorabookstore.model.Order;
import com.librorabookstore.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    @Autowired
    private OrderService orderService;

    // Check if admin is logged in
    private boolean isAdminLoggedIn(HttpSession session) {
        return session.getAttribute("loggedInAdmin") != null;
    }

    // View all orders with filters
    @GetMapping
    public String viewAllOrders(@RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "10") int size,
                                @RequestParam(defaultValue = "") String keyword,
                                @RequestParam(required = false) String status,
                                HttpSession session,
                                Model model) {

        if (!isAdminLoggedIn(session)) {
            return "redirect:/login";
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("orderDate").descending());
        Page<Order> ordersPage;

        // Always initialize these
        String finalKeyword = keyword != null ? keyword.trim() : "";
        Order.Status statusFilter = null;

        if (!finalKeyword.isEmpty()) {
            ordersPage = orderService.searchOrders(finalKeyword, pageable);
        } else if (status != null && !status.isEmpty()) {
            try {
                statusFilter = Order.Status.valueOf(status.toUpperCase());
                ordersPage = orderService.getOrdersByStatus(statusFilter, pageable);
            } catch (IllegalArgumentException e) {
                ordersPage = orderService.getOrdersPaginated(pageable);
            }
        } else {
            ordersPage = orderService.getOrdersPaginated(pageable);
        }

        model.addAttribute("orders", ordersPage.getContent());
        model.addAttribute("currentPage", ordersPage.getNumber());
        model.addAttribute("totalPages", ordersPage.getTotalPages());
        model.addAttribute("totalItems", ordersPage.getTotalElements());
        model.addAttribute("pageSize", size);
        model.addAttribute("keyword", finalKeyword);
        model.addAttribute("statusFilter", statusFilter); // Always present (can be null)
        model.addAttribute("statuses", Order.Status.values());
        return "order/admin-list";
    }

    // View order details
    @GetMapping("/{id}")
    public String viewOrderDetails(@PathVariable Long id,
                                   HttpSession session,
                                   Model model) {

        if (!isAdminLoggedIn(session)) {
            return "redirect:/login";
        }

        Order order = orderService.getOrderById(id);
        model.addAttribute("order", order);
        model.addAttribute("statuses", Order.Status.values());
        return "order/admin-details";
    }

    // Update order status
    @PostMapping("/{id}/status")
    public String updateOrderStatus(@PathVariable Long id,
                                    @RequestParam String status,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {

        if (!isAdminLoggedIn(session)) {
            return "redirect:/login";
        }

        try {
            Order.Status statusEnum = Order.Status.valueOf(status.toUpperCase());
            orderService.updateOrderStatus(id, statusEnum);
            redirectAttributes.addFlashAttribute("successMessage", "Order status updated successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid status value");
        }

        return "redirect:/admin/orders/" + id;
    }

    // Delete order
    @PostMapping("/{id}/delete")
    public String deleteOrder(@PathVariable Long id,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {

        if (!isAdminLoggedIn(session)) {
            return "redirect:/login";
        }

        try {
            orderService.deleteOrderByAdmin(id);
            redirectAttributes.addFlashAttribute("successMessage", "Order deleted successfully!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/orders";
    }
}
