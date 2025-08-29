package com.librorabookstore.controller;

import com.librorabookstore.model.SupportTicket;
import com.librorabookstore.service.SupportTicketService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/support-tickets")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"}, allowCredentials = "true")
public class SupportTicketRestController {

    @Autowired
    private SupportTicketService supportTicketService;

    @GetMapping
    public ResponseEntity<List<SupportTicket>> getAllTickets() {
        return ResponseEntity.ok(supportTicketService.getAllTickets());
    }

    @GetMapping("/paginated")
    public ResponseEntity<Page<SupportTicket>> getTicketsPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<SupportTicket> result;

        keyword = keyword.trim();

        if (!keyword.isEmpty()) {
            result = supportTicketService.searchTickets(keyword, pageable);
        } else if (status != null || priority != null) {
            result = supportTicketService.getTicketsByFilters(status, priority, pageable);
        } else {
            result = supportTicketService.getTicketsPaginated(pageable);
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SupportTicket> getTicketById(@PathVariable Long id) {
        SupportTicket ticket = supportTicketService.getTicketById(id);
        if (ticket != null) {
            return ResponseEntity.ok(ticket);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<SupportTicket>> getTicketsByCustomer(@PathVariable Long customerId) {
        List<SupportTicket> tickets = supportTicketService.getTicketsByCustomer(customerId);
        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<SupportTicket>> getTicketsByStatus(@PathVariable String status) {
        List<SupportTicket> tickets = supportTicketService.getTicketsByStatus(status);
        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/priority/{priority}")
    public ResponseEntity<List<SupportTicket>> getTicketsByPriority(@PathVariable String priority) {
        List<SupportTicket> tickets = supportTicketService.getTicketsByPriority(priority);
        return ResponseEntity.ok(tickets);
    }

    @PostMapping
    public ResponseEntity<?> createTicket(@Valid @RequestBody SupportTicket ticket) {
        try {
            SupportTicket created = supportTicketService.saveTicket(ticket);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTicket(@PathVariable Long id, @Valid @RequestBody SupportTicket ticket) {
        try {
            SupportTicket updated = supportTicketService.updateTicket(id, ticket);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateTicketStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            SupportTicket updated = supportTicketService.updateTicketStatus(id, status);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}/priority")
    public ResponseEntity<?> updateTicketPriority(@PathVariable Long id, @RequestParam String priority) {
        try {
            SupportTicket updated = supportTicketService.updateTicketPriority(id, priority);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}/reply")
    public ResponseEntity<?> updateTicketReply(@PathVariable Long id, @RequestBody Map<String, String> replyData) {
        try {
            String adminReply = replyData.get("adminReply");
            if (adminReply == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "adminReply field is required"));
            }
            SupportTicket updated = supportTicketService.updateTicketReply(id, adminReply);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTicket(@PathVariable Long id) {
        supportTicketService.deleteTicket(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> getTicketCount() {
        long count = supportTicketService.getTicketCount();
        return ResponseEntity.ok(Map.of("count", count));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getTicketStats() {
        Map<String, Object> stats = supportTicketService.getTicketStats();
        return ResponseEntity.ok(stats);
    }
}
