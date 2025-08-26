package com.librorabookstore.repository;

import com.librorabookstore.model.SupportTicket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SupportTicketRepository extends JpaRepository<SupportTicket, Long> {

    List<SupportTicket> findByCustomerId(Long customerId);

    List<SupportTicket> findByStatus(SupportTicket.Status status);

    List<SupportTicket> findByPriority(SupportTicket.Priority priority);

    @Query("SELECT s FROM SupportTicket s WHERE " +
           "LOWER(s.subject) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.message) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.customerName) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<SupportTicket> searchTickets(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT s FROM SupportTicket s WHERE " +
           "(:status IS NULL OR s.status = :status) AND " +
           "(:priority IS NULL OR s.priority = :priority)")
    Page<SupportTicket> findByFilters(@Param("status") SupportTicket.Status status, @Param("priority") SupportTicket.Priority priority, Pageable pageable);

    @Query("SELECT COUNT(s) FROM SupportTicket s WHERE s.status = :status")
    long countByStatus(@Param("status") SupportTicket.Status status);

    @Query("SELECT COUNT(s) FROM SupportTicket s WHERE s.priority = :priority")
    long countByPriority(@Param("priority") SupportTicket.Priority priority);
}
