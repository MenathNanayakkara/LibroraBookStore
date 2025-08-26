package com.librorabookstore.controller;

import com.librorabookstore.model.Feedback;
import com.librorabookstore.service.FeedbackService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotBlank;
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
@RequestMapping("/admin/feedback")
public class AdminFeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    private boolean isAdminLoggedIn(HttpSession session) {
        return session.getAttribute("loggedInAdmin") != null;
    }

    @GetMapping
    public String viewAllFeedbacks(@RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(defaultValue = "") String keyword,
                                   @RequestParam(required = false) Boolean responded,
                                   HttpSession session,
                                   Model model) {

        if (!isAdminLoggedIn(session)) {
            return "redirect:/login";
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Feedback> feedbacksPage;

        if (keyword != null && !keyword.isEmpty()) {
            feedbacksPage = feedbackService.searchFeedbacks(keyword, pageable);
            model.addAttribute("keyword", keyword);
        } else if (responded != null) {
            feedbacksPage = feedbackService.getFeedbacksByStatus(responded, pageable);
            model.addAttribute("respondedFilter", responded);
        } else {
            feedbacksPage = feedbackService.getFeedbacksPaginated(pageable);
        }

        model.addAttribute("feedbacks", feedbacksPage.getContent());
        model.addAttribute("currentPage", feedbacksPage.getNumber());
        model.addAttribute("totalPages", feedbacksPage.getTotalPages());
        model.addAttribute("totalItems", feedbacksPage.getTotalElements());
        model.addAttribute("pageSize", size);
        return "feedback/admin-list";
    }

    @GetMapping("/{id}")
    public String viewFeedback(@PathVariable Long id,
                               HttpSession session,
                               Model model) {

        if (!isAdminLoggedIn(session)) {
            return "redirect:/login";
        }

        Feedback feedback = feedbackService.getFeedbackById(id);
        model.addAttribute("feedback", feedback);
        return "feedback/admin-view";
    }

    @GetMapping("/{id}/respond")
    public String showResponseForm(@PathVariable Long id,
                                   HttpSession session,
                                   Model model) {

        if (!isAdminLoggedIn(session)) {
            return "redirect:/login";
        }

        Feedback feedback = feedbackService.getFeedbackById(id);
        model.addAttribute("feedback", feedback);
        return "feedback/admin-respond";
    }

    @PostMapping("/{id}/respond")
    public String submitResponse(@PathVariable Long id,
                                 @RequestParam("response") @NotBlank(message = "Response cannot be empty") String response,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {

        if (!isAdminLoggedIn(session)) {
            return "redirect:/login";
        }

        feedbackService.updateFeedbackResponse(id, response);
        redirectAttributes.addFlashAttribute("successMessage", "Response submitted successfully!");
        return "redirect:/admin/feedback";
    }

    @PostMapping("/{id}/delete")
    public String deleteFeedback(@PathVariable Long id,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {

        if (!isAdminLoggedIn(session)) {
            return "redirect:/login";
        }

        feedbackService.deleteFeedback(id);
        redirectAttributes.addFlashAttribute("successMessage", "Feedback deleted successfully!");
        return "redirect:/admin/feedback";
    }
}
