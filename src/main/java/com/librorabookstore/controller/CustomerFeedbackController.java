package com.librorabookstore.controller;

import com.librorabookstore.model.Customer;
import com.librorabookstore.model.Feedback;
import com.librorabookstore.service.CustomerService;
import com.librorabookstore.service.FeedbackService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/feedback")
public class CustomerFeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private CustomerService customerService;

    private Long getLoggedInCustomerId(HttpSession session) {
        Long customerId = (Long) session.getAttribute("customerId");
        if (customerId == null) {
            // In a real app, redirect to login instead
            throw new IllegalStateException("No customer logged in. Please log in first.");
        }
        return customerId;
    }

    @GetMapping("/submit")
    public String showFeedbackForm(Model model, HttpSession session) {
        model.addAttribute("feedback", new Feedback());
        model.addAttribute("customerId", getLoggedInCustomerId(session));
        return "feedback/submit";
    }

    @PostMapping("/submit")
    public String submitFeedback(@Valid @ModelAttribute("feedback") Feedback feedback,
                                 BindingResult result,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "feedback/submit";
        }

        Long customerId = getLoggedInCustomerId(session);
        Customer customer = customerService.getCustomerById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        feedback.setCustomer(customer);

        feedbackService.saveFeedback(feedback);
        redirectAttributes.addFlashAttribute("successMessage", "Thank you for your feedback! We'll get back to you soon.");
        return "redirect:/feedback/my";
    }

    @GetMapping("/my")
    public String viewMyFeedbacks(@RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "5") int size,
                                  HttpSession session,
                                  Model model) {

        Long customerId = getLoggedInCustomerId(session);
        model.addAttribute("feedbacks",
                feedbackService.getCustomerFeedbacks(customerId,
                        org.springframework.data.domain.PageRequest.of(page, size)));
        model.addAttribute("customerId", customerId);
        return "feedback/my-feedbacks";
    }
}
