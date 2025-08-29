package com.librorabookstore.service.impl;

import com.librorabookstore.model.AuditLog;
import com.librorabookstore.model.SupportTicket;
import com.librorabookstore.repository.SupportTicketRepository;
import com.librorabookstore.service.AuditService;
import com.librorabookstore.service.SupportTicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SupportTicketServiceImpl implements SupportTicketService {

    @Autowired
    private SupportTicketRepository supportTicketRepository;

    @Autowired
    private AuditService auditService;

    @Override
    public List<SupportTicket> getAllTickets() {
        return supportTicketRepository.findAll();
    }

    @Override
    public Page<SupportTicket> getTicketsPaginated(Pageable pageable) {
        return supportTicketRepository.findAll(pageable);
    }

    @Override
    public Page<SupportTicket> searchTickets(String keyword, Pageable pageable) {
        return supportTicketRepository.searchTickets(keyword, pageable);
    }

    @Override
    public Page<SupportTicket> getTicketsByFilters(String status, String priority, Pageable pageable) {
        SupportTicket.Status ticketStatus = null;
        SupportTicket.Priority ticketPriority = null;

        if (status != null && !status.trim().isEmpty()) {
            try {
                String normalizedStatus = status.toLowerCase().replace("-", "_");
                ticketStatus = SupportTicket.Status.valueOf(normalizedStatus);
            } catch (IllegalArgumentException e) {
                // Invalid status, will be treated as null
            }
        }

        if (priority != null && !priority.trim().isEmpty()) {
            try {
                String normalizedPriority = priority.toLowerCase();
                ticketPriority = SupportTicket.Priority.valueOf(normalizedPriority);
            } catch (IllegalArgumentException e) {
                // Invalid priority, will be treated as null
            }
        }

        return supportTicketRepository.findByFilters(ticketStatus, ticketPriority, pageable);
    }

    @Override
    public SupportTicket getTicketById(Long id) {
        return supportTicketRepository.findById(id).orElse(null);
    }

    @Override
    public List<SupportTicket> getTicketsByCustomer(Long customerId) {
        return supportTicketRepository.findByCustomerId(customerId);
    }

    @Override
    public List<SupportTicket> getTicketsByStatus(String status) {
        try {
            // Handle both legacy uppercase and new lowercase values
            String normalizedStatus = status.toLowerCase().replace("-", "_");
            SupportTicket.Status ticketStatus = SupportTicket.Status.valueOf(normalizedStatus);
            return supportTicketRepository.findByStatus(ticketStatus);
        } catch (IllegalArgumentException e) {
            return List.of();
        }
    }

    @Override
    public List<SupportTicket> getTicketsByPriority(String priority) {
        try {
            // Handle both legacy uppercase and new lowercase values
            String normalizedPriority = priority.toLowerCase();
            SupportTicket.Priority ticketPriority = SupportTicket.Priority.valueOf(normalizedPriority);
            return supportTicketRepository.findByPriority(ticketPriority);
        } catch (IllegalArgumentException e) {
            return List.of();
        }
    }

    @Override
    public SupportTicket saveTicket(SupportTicket ticket) {
        SupportTicket savedTicket = supportTicketRepository.save(ticket);

        // Log the support ticket creation action (customer action)
        auditService.logCustomerAction(AuditLog.ActionType.CREATE, "support_ticket", savedTicket.getId(),
                                      "Ticket #" + savedTicket.getId(),
                                      "Customer " + savedTicket.getCustomerName() + " created support ticket #" + savedTicket.getId() + ": " + savedTicket.getSubject(),
                                      savedTicket.getCustomerId(), savedTicket.getCustomerName());

        return savedTicket;
    }

    @Override
    public SupportTicket updateTicket(Long id, SupportTicket ticket) {
        SupportTicket existingTicket = getTicketById(id);
        if (existingTicket != null) {
            // Store old values for audit log
            SupportTicket oldTicket = new SupportTicket();
            oldTicket.setId(existingTicket.getId());
            oldTicket.setSubject(existingTicket.getSubject());
            oldTicket.setMessage(existingTicket.getMessage());
            oldTicket.setStatus(existingTicket.getStatus());
            oldTicket.setPriority(existingTicket.getPriority());

            ticket.setId(id);
            ticket.setCreatedAt(existingTicket.getCreatedAt());
            SupportTicket updatedTicket = supportTicketRepository.save(ticket);

            // Log the support ticket update action (customer action)
            auditService.logCustomerActionWithValues(AuditLog.ActionType.UPDATE, "support_ticket", updatedTicket.getId(),
                                                    "Ticket #" + updatedTicket.getId(),
                                                    oldTicket, updatedTicket,
                                                    "Customer " + updatedTicket.getCustomerName() + " updated support ticket #" + updatedTicket.getId(),
                                                    updatedTicket.getCustomerId(), updatedTicket.getCustomerName());

            return updatedTicket;
        }
        throw new RuntimeException("Support ticket not found with id: " + id);
    }

    @Override
    public SupportTicket updateTicketStatus(Long id, String status) {
        SupportTicket ticket = getTicketById(id);
        if (ticket != null) {
            try {
                SupportTicket.Status oldStatus = ticket.getStatus();
                String normalizedStatus = status.toLowerCase().replace("-", "_");
                ticket.setStatus(SupportTicket.Status.valueOf(normalizedStatus));
                SupportTicket updatedTicket = supportTicketRepository.save(ticket);

                // Log the support ticket status update action (admin action)
                auditService.logAction(AuditLog.UserType.ADMIN, 1L, "System Admin",
                                     AuditLog.ActionType.UPDATE, "support_ticket", updatedTicket.getId(),
                                     "Ticket #" + updatedTicket.getId(),
                                     null, null,
                                     "Support ticket #" + updatedTicket.getId() + " status changed from " + oldStatus + " to " + status + " for customer " + updatedTicket.getCustomerName());

                return updatedTicket;
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid status: " + status);
            }
        }
        throw new RuntimeException("Support ticket not found with id: " + id);
    }

    @Override
    public SupportTicket updateTicketPriority(Long id, String priority) {
        SupportTicket ticket = getTicketById(id);
        if (ticket != null) {
            try {
                String normalizedPriority = priority.toLowerCase();
                ticket.setPriority(SupportTicket.Priority.valueOf(normalizedPriority));
                return supportTicketRepository.save(ticket);
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid priority: " + priority);
            }
        }
        throw new RuntimeException("Support ticket not found with id: " + id);
    }

    @Override
    public SupportTicket updateTicketReply(Long id, String adminReply) {
        SupportTicket ticket = getTicketById(id);
        if (ticket != null) {
            ticket.setAdminReply(adminReply);
            SupportTicket updatedTicket = supportTicketRepository.save(ticket);

            // Log the admin reply action
            auditService.logAction(AuditLog.UserType.ADMIN, 1L, "System Admin",
                                 AuditLog.ActionType.UPDATE, "support_ticket", updatedTicket.getId(),
                                 "Ticket #" + updatedTicket.getId(),
                                 null, null,
                                 "Admin replied to support ticket #" + updatedTicket.getId() + " for customer " + updatedTicket.getCustomerName());

            return updatedTicket;
        }
        throw new RuntimeException("Support ticket not found with id: " + id);
    }

    @Override
    public void deleteTicket(Long id) {
        SupportTicket ticket = getTicketById(id);
        if (ticket != null) {
            // Log the support ticket deletion action before deleting
            auditService.logAction(AuditLog.UserType.ADMIN, 1L, "System Admin",
                                 AuditLog.ActionType.DELETE, "support_ticket", ticket.getId(),
                                 "Ticket #" + ticket.getId(),
                                 null, null,
                                 "Support ticket #" + ticket.getId() + " deleted for customer " + ticket.getCustomerName());

            supportTicketRepository.deleteById(id);
        }
    }

    @Override
    public long getTicketCount() {
        return supportTicketRepository.count();
    }

    @Override
    public Map<String, Object> getTicketStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalTickets", supportTicketRepository.count());
        stats.put("openTickets", supportTicketRepository.countByStatus(SupportTicket.Status.open));
        stats.put("inProgressTickets", supportTicketRepository.countByStatus(SupportTicket.Status.in_progress));
        stats.put("resolvedTickets", supportTicketRepository.countByStatus(SupportTicket.Status.resolved));
        stats.put("closedTickets", supportTicketRepository.countByStatus(SupportTicket.Status.closed));
        stats.put("highPriorityTickets", supportTicketRepository.countByPriority(SupportTicket.Priority.high));
        stats.put("mediumPriorityTickets", supportTicketRepository.countByPriority(SupportTicket.Priority.medium));
        stats.put("lowPriorityTickets", supportTicketRepository.countByPriority(SupportTicket.Priority.low));
        return stats;
    }
}
