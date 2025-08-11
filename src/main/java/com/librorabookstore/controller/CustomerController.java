package com.librorabookstore.controller;

import com.librorabookstore.model.Customer;
import com.librorabookstore.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final PasswordEncoder passwordEncoder;

    public CustomerController(CustomerService customerService, PasswordEncoder passwordEncoder) {
        this.customerService = customerService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("customer", new Customer());
        return "customer/register";
    }

    @PostMapping("/register")
    public String registerCustomer(@Valid @ModelAttribute("customer") Customer customer,
                                   BindingResult result,
                                   RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "customer/register";
        }

        if (customerService.existsByEmail(customer.getEmail())) {
            result.rejectValue("email", "error.customer", "Email is already registered");
            return "customer/register";
        }

        if (customerService.existsByPhone(customer.getPhone())) {
            result.rejectValue("phone", "error.customer", "Phone number is already registered");
            return "customer/register";
        }

        // ✅ Encode password before saving
        customer.setPassword(passwordEncoder.encode(customer.getPassword()));
        customerService.saveCustomer(customer);
        redirectAttributes.addFlashAttribute("successMessage", "Customer registered successfully!");
        return "redirect:/customers";
    }

    @GetMapping
    public String getAllCustomers(@RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "5") int size,
                                  @RequestParam(defaultValue = "") String keyword,
                                  Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        String cleanKeyword = keyword.trim();

        Page<Customer> customersPage;
        if (!cleanKeyword.isEmpty()) {
            customersPage = customerService.searchCustomers(cleanKeyword, pageable);
        } else {
            customersPage = customerService.getCustomersPaginated(pageable);
        }

        model.addAttribute("customers", customersPage.getContent());
        model.addAttribute("currentPage", customersPage.getNumber());
        model.addAttribute("totalPages", customersPage.getTotalPages());
        model.addAttribute("totalItems", customersPage.getTotalElements());
        model.addAttribute("pageSize", size);
        model.addAttribute("keyword", cleanKeyword);

        return "customer/list";
    }

    @GetMapping("/{id}")
    public String getCustomerById(@PathVariable Long id, Model model) {
        Customer customer = customerService.getCustomerById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
        model.addAttribute("customer", customer);
        return "customer/view";
    }

    @GetMapping("/{id}/edit")
    public String showUpdateForm(@PathVariable Long id, Model model) {
        Customer customer = customerService.getCustomerById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
        model.addAttribute("customer", customer);
        return "customer/update";
    }

    @PostMapping("/{id}/update")
    public String updateCustomer(@PathVariable Long id,
                                 @Valid @ModelAttribute("customer") Customer customerDetails,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "customer/update";
        }

        Customer existingCustomer = customerService.getCustomerById(id).orElse(null);
        if (existingCustomer == null) {
            throw new RuntimeException("Customer not found");
        }

        if (!existingCustomer.getEmail().equals(customerDetails.getEmail()) &&
                customerService.existsByEmail(customerDetails.getEmail())) {
            result.rejectValue("email", "error.customer", "Email is already registered");
            return "customer/update";
        }

        if (!existingCustomer.getPhone().equals(customerDetails.getPhone()) &&
                customerService.existsByPhone(customerDetails.getPhone())) {
            result.rejectValue("phone", "error.customer", "Phone number is already registered");
            return "customer/update";
        }

        customerService.updateCustomer(id, customerDetails);
        redirectAttributes.addFlashAttribute("successMessage", "Customer updated successfully!");
        return "redirect:/customers";
    }

    @PostMapping("/{id}/delete")
    public String deleteCustomer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        customerService.deleteCustomer(id);
        redirectAttributes.addFlashAttribute("successMessage", "Customer deleted successfully!");
        return "redirect:/customers";
    }
}
