package com.librorabookstore.service;

import com.librorabookstore.model.SupportTicket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface SupportTicketService {

    List<SupportTicket> getAllTickets();

    Page<SupportTicket> getTicketsPaginated(Pageable pageable);

    Page<SupportTicket> searchTickets(String keyword, Pageable pageable);

    Page<SupportTicket> getTicketsByFilters(String status, String priority, Pageable pageable);

    SupportTicket getTicketById(Long id);

    List<SupportTicket> getTicketsByCustomer(Long customerId);

    List<SupportTicket> getTicketsByStatus(String status);

    List<SupportTicket> getTicketsByPriority(String priority);

    SupportTicket saveTicket(SupportTicket ticket);

    SupportTicket updateTicket(Long id, SupportTicket ticket);

    SupportTicket updateTicketStatus(Long id, String status);

    SupportTicket updateTicketPriority(Long id, String priority);

    SupportTicket updateTicketReply(Long id, String adminReply);

    void deleteTicket(Long id);

    long getTicketCount();

    Map<String, Object> getTicketStats();
}
