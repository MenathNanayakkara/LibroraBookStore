package com.librorabookstore.controller;

import com.librorabookstore.model.Admin;
import com.librorabookstore.service.AdminService;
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

@Controller
@RequestMapping("/admins")
public class AdminController {

    @Autowired
    private AdminService adminService;

    // Check if user is logged in and has SUPER_ADMIN role
    private boolean isSuperAdmin(HttpSession session) {
        Admin loggedInAdmin = (Admin) session.getAttribute("loggedInAdmin");
        return loggedInAdmin != null && loggedInAdmin.getRole() == Admin.Role.SUPER_ADMIN;
    }

    // Display all admins with pagination
    @GetMapping
    public String getAllAdmins(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "5") int size,
                               HttpSession session,
                               Model model) {

        if (!isSuperAdmin(session)) {
            return "redirect:/login";
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("username").ascending());
        Page<Admin> adminsPage = adminService.getAdminsPaginated(pageable);

        model.addAttribute("admins", adminsPage.getContent());
        model.addAttribute("currentPage", adminsPage.getNumber());
        model.addAttribute("totalPages", adminsPage.getTotalPages());
        model.addAttribute("totalItems", adminsPage.getTotalElements());
        model.addAttribute("pageSize", size);

        return "admin/list";
    }

    // Display create admin form
    @GetMapping("/new")
    public String showCreateForm(HttpSession session, Model model) {
        if (!isSuperAdmin(session)) {
            return "redirect:/login";
        }

        model.addAttribute("admin", new Admin());
        model.addAttribute("roles", Admin.Role.values());
        return "admin/create";
    }

    // Handle create admin
    @PostMapping("/new")
    public String createAdmin(@Valid @ModelAttribute("admin") Admin admin,
                              BindingResult result,
                              HttpSession session,
                              Model model,
                              RedirectAttributes redirectAttributes) {

        if (!isSuperAdmin(session)) {
            return "redirect:/login";
        }

        if (result.hasErrors()) {
            model.addAttribute("roles", Admin.Role.values());
            return "admin/create";
        }

        // Check if username already exists
        if (adminService.existsByUsername(admin.getUsername())) {
            result.rejectValue("username", "error.admin", "Username is already taken");
            model.addAttribute("roles", Admin.Role.values());
            return "admin/create";
        }

        adminService.saveAdmin(admin);
        redirectAttributes.addFlashAttribute("successMessage", "Admin created successfully!");
        return "redirect:/admins";
    }

    // Display update form
    @GetMapping("/{id}/edit")
    public String showUpdateForm(@PathVariable Long id,
                                 HttpSession session,
                                 Model model) {

        if (!isSuperAdmin(session)) {
            return "redirect:/login";
        }

        Admin admin = adminService.getAdminById(id)
                .orElseThrow(() -> new RuntimeException("Admin not found with id: " + id));

        // Prevent editing the current logged-in admin's role if it's SUPER_ADMIN
        Admin loggedInAdmin = (Admin) session.getAttribute("loggedInAdmin");
        boolean canEditRole = !(loggedInAdmin.getId().equals(id) && loggedInAdmin.getRole() == Admin.Role.SUPER_ADMIN);

        model.addAttribute("admin", admin);
        model.addAttribute("roles", Admin.Role.values());
        model.addAttribute("canEditRole", canEditRole);
        return "admin/update";
    }

    // Handle update
    @PostMapping("/{id}/update")
    public String updateAdmin(@PathVariable Long id,
                              @Valid @ModelAttribute("admin") Admin adminDetails,
                              BindingResult result,
                              HttpSession session,
                              Model model,
                              RedirectAttributes redirectAttributes) {

        if (!isSuperAdmin(session)) {
            return "redirect:/login";
        }

        if (result.hasErrors()) {
            model.addAttribute("roles", Admin.Role.values());
            model.addAttribute("canEditRole", true);
            return "admin/update";
        }

        // Check if username is changed and already exists
        Admin existingAdmin = adminService.getAdminById(id).orElse(null);
        if (existingAdmin != null && !existingAdmin.getUsername().equals(adminDetails.getUsername())) {
            if (adminService.existsByUsernameAndIdNot(adminDetails.getUsername(), id)) {
                result.rejectValue("username", "error.admin", "Username is already taken");
                model.addAttribute("roles", Admin.Role.values());
                model.addAttribute("canEditRole", true);
                return "admin/update";
            }
        }

        // Prevent changing SUPER_ADMIN role if it's the last one
        if (existingAdmin.getRole() == Admin.Role.SUPER_ADMIN &&
                adminDetails.getRole() != Admin.Role.SUPER_ADMIN) {

            long superAdminCount = adminService.getAllAdmins().stream()
                    .filter(a -> a.getRole() == Admin.Role.SUPER_ADMIN)
                    .count();

            if (superAdminCount <= 1) {
                result.rejectValue("role", "error.admin", "Cannot change the role of the last SUPER_ADMIN");
                model.addAttribute("roles", Admin.Role.values());
                model.addAttribute("canEditRole", true);
                return "admin/update";
            }
        }

        adminService.updateAdmin(id, adminDetails);
        redirectAttributes.addFlashAttribute("successMessage", "Admin updated successfully!");
        return "redirect:/admins";
    }

    // Handle delete
    @PostMapping("/{id}/delete")
    public String deleteAdmin(@PathVariable Long id,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {

        if (!isSuperAdmin(session)) {
            return "redirect:/login";
        }

        try {
            adminService.deleteAdmin(id);
            redirectAttributes.addFlashAttribute("successMessage", "Admin deleted successfully!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admins";
    }

        @GetMapping("/admin")
        public String adminDashboard(Model model) {
            return "admin/dashboard";
        }

        @GetMapping("/admins")
        public String adminsList(Model model) {
            return "admin/admins";
        }

        @GetMapping("/admin/books")
        public String adminBooks(Model model) {
            return "admin/books";
        }

        @GetMapping("/customers")
        public String customers(Model model) {
            return "admin/customers";
        }

        @GetMapping("/admin/orders")
        public String orders(Model model) {
            return "admin/orders";
        }

        @GetMapping("/admin/feedback")
        public String feedback(Model model) {
            return "admin/feedback";
        }

        @GetMapping("/promotions")
        public String promotions(Model model) {
            return "admin/promotions";
        }

        @GetMapping("/logout")
        public String logout() {
            // In real app: invalidate session
            return "redirect:/";
        }
}
