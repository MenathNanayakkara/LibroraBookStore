package com.librorabookstore.controller;

import com.librorabookstore.model.Admin;
import com.librorabookstore.model.User;
import com.librorabookstore.service.AdminService;
import com.librorabookstore.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String showLoginForm(Model model) {
        // Always add a fresh Admin object for the form
        model.addAttribute("admin", new Admin());
        // errorMessage will come from flash attributes (not URL params)
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("admin") Admin admin,
                        BindingResult result,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "auth/login";
        }

        // Try to authenticate using the unified User table first
        var userOpt = userService.authenticateUser(admin.getUsername(), admin.getPassword());
        if (userOpt.isPresent()) {
            User user = userOpt.get();

            // Check if user is an admin type
            if (user.getUserType() == User.UserType.admin ||
                user.getUserType() == User.UserType.super_admin ||
                user.getUserType() == User.UserType.manager) {

                // Update last login time
                userService.updateLastLogin(user.getId());

                // Get the corresponding Admin entity for session
                Admin authenticatedAdmin = adminService.getAdminByUsername(admin.getUsername()).orElse(null);
                if (authenticatedAdmin == null) {
                    redirectAttributes.addFlashAttribute("errorMessage", "Admin profile not found.");
                    return "redirect:/auth/login";
                }

                session.setAttribute("loggedInAdmin", authenticatedAdmin);
                session.setAttribute("adminRole", authenticatedAdmin.getRole());
                session.setAttribute("loggedInUser", user);

                if (user.getUserType() == User.UserType.super_admin) {
                    return "redirect:/admins";
                } else {
                    return "redirect:/dashboard";
                }
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Access denied. Admin privileges required.");
                return "redirect:/auth/login";
            }
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid username or password");
            return "redirect:/auth/login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("successMessage", "You have been logged out successfully.");
        return "redirect:/auth/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Admin loggedInAdmin = (Admin) session.getAttribute("loggedInAdmin");
        if (loggedInAdmin == null) {
            return "redirect:/auth/login";
        }
        model.addAttribute("admin", loggedInAdmin);
        return "auth/dashboard";
    }
}
