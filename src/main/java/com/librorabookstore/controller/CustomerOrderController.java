package com.librorabookstore.controller;

import com.librorabookstore.model.*;
import com.librorabookstore.model.Book;
import com.librorabookstore.model.Customer;
import com.librorabookstore.model.Order;
import com.librorabookstore.model.OrderItem;
import com.librorabookstore.service.BookService;
import com.librorabookstore.service.CustomerService;
import com.librorabookstore.service.OrderService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/orders")
public class CustomerOrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private BookService bookService;

    /**
     * Ensure there is a valid logged-in customer id in session.
     * If missing, create a demo customer and store its id in session.
     */
    private Long getLoggedInCustomerId(HttpSession session) {
        Long customerId = (Long) session.getAttribute("customerId");
        if (customerId == null) {
            // Try to reuse the first existing customer
            List<Customer> customers = customerService.getAllCustomers();
            if (!customers.isEmpty()) {
                customerId = customers.get(0).getId();
            } else {
                // Create and persist a default demo customer, then use its generated id
                Customer defaultCustomer = new Customer();
                defaultCustomer.setName("Demo Customer");
                defaultCustomer.setEmail("demo@example.com");
                defaultCustomer.setPassword("password123"); // meets @Size(min=6)
                defaultCustomer.setAddress("123 Demo Street");
                defaultCustomer.setPhone("+12345678901");    // valid E.164 per @Pattern
                Customer saved = customerService.saveCustomer(defaultCustomer);
                customerId = saved.getId();
            }
            session.setAttribute("customerId", customerId);
        }
        return customerId;
    }

    // Show order form (cart checkout)
    @GetMapping("/checkout")
    public String showCheckoutForm(@RequestParam Long[] bookIds,
                                   @RequestParam Integer[] quantities,
                                   HttpSession session,
                                   Model model) {

        if (bookIds == null || bookIds.length == 0) {
            return "redirect:/books";
        }

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (int i = 0; i < bookIds.length; i++) {
            Book book = bookService.getBookById(bookIds[i]);
            if (book == null) continue; // or handle missing book gracefully

            Integer quantity = (quantities != null && i < quantities.length) ? quantities[i] : 1;

            // Validate quantity against stock
            if (quantity == null || quantity <= 0) quantity = 1;
            if (book.getStock() != null && quantity > book.getStock()) {
                quantity = book.getStock();
            }

            OrderItem item = new OrderItem(book, quantity, book.getPrice());
            orderItems.add(item);
            totalAmount = totalAmount.add(item.getSubtotal());
        }

        Long customerId = getLoggedInCustomerId(session);
        Customer customer = customerService.getCustomerById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + customerId));

        Order order = new Order(customer, totalAmount);

        model.addAttribute("order", order);
        model.addAttribute("orderItems", orderItems);
        model.addAttribute("customer", customer);
        return "order/checkout";
    }

    // Process order creation
    @PostMapping("/checkout")
    public String processOrder(@Valid @ModelAttribute("order") Order order,
                               BindingResult result,
                               @RequestParam Long[] bookIds,
                               @RequestParam Integer[] quantities,
                               HttpSession session,
                               RedirectAttributes redirectAttributes,
                               Model model) {

        Long customerId = getLoggedInCustomerId(session);
        Customer customer = customerService.getCustomerById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + customerId));

        // Rebuild order items for error case
        List<OrderItem> orderItems = new ArrayList<>();
        if (bookIds != null) {
            for (int i = 0; i < bookIds.length; i++) {
                Book book = bookService.getBookById(bookIds[i]);
                if (book == null) continue;
                Integer qty = (quantities != null && i < quantities.length) ? quantities[i] : 1;
                if (qty <= 0) qty = 1;
                if (book.getStock() != null && qty > book.getStock()) {
                    qty = book.getStock();
                }
                orderItems.add(new OrderItem(book, qty, book.getPrice()));
            }
        }

        if (result.hasErrors()) {
            model.addAttribute("orderItems", orderItems);
            model.addAttribute("customer", customer);
            return "order/checkout";
        }

        order.setCustomer(customer);

        try {
            Order savedOrder = orderService.createOrder(order, orderItems);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Order placed successfully! Order ID: " + savedOrder.getId());
            return "redirect:/orders/history";
        } catch (RuntimeException e) {
            model.addAttribute("orderItems", orderItems);
            model.addAttribute("customer", customer);
            model.addAttribute("errorMessage", e.getMessage());
            return "order/checkout";
        }
    }

    // View order history
    @GetMapping("/history")
    public String viewOrderHistory(@RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "5") int size,
                                   HttpSession session,
                                   Model model) {

        Long customerId = getLoggedInCustomerId(session);
        Pageable pageable = PageRequest.of(page, size, Sort.by("orderDate").descending());
        Page<Order> ordersPage = orderService.getCustomerOrders(customerId, pageable);

        model.addAttribute("orders", ordersPage.getContent());
        model.addAttribute("currentPage", ordersPage.getNumber());
        model.addAttribute("totalPages", ordersPage.getTotalPages());
        model.addAttribute("totalItems", ordersPage.getTotalElements());
        model.addAttribute("pageSize", size);
        return "order/history";
    }

    // View order details
    @GetMapping("/{id}")
    public String viewOrderDetails(@PathVariable Long id,
                                   HttpSession session,
                                   Model model) {

        Order order = orderService.getOrderById(id);
        if (order == null) {
            return "redirect:/orders/history";
        }
        // Verify customer owns this order
        if (order.getCustomer() == null ||
                order.getCustomer().getId() == null ||
                !order.getCustomer().getId().equals(getLoggedInCustomerId(session))) {
            return "redirect:/orders/history";
        }

        model.addAttribute("order", order);
        return "order/details";
    }
}
