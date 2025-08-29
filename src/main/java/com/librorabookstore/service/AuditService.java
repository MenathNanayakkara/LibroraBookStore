package com.librorabookstore.service;

import com.librorabookstore.model.Admin;
import com.librorabookstore.model.AuditLog;
import com.librorabookstore.model.Book;
import com.librorabookstore.model.SupportTicket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface AuditService {

    /**
     * Log an action performed by a user
     */
    void logAction(AuditLog auditLog);

    /**
     * Log an action with detailed information
     */
    void logAction(AuditLog.UserType userType, Long userId, String userName,
                   AuditLog.ActionType actionType, String entityType, Long entityId,
                   String entityName, String description);

    /**
     * Log an action with old and new values for updates
     */
    void logAction(AuditLog.UserType userType, Long userId, String userName,
                   AuditLog.ActionType actionType, String entityType, Long entityId,
                   String entityName, String oldValues, String newValues, String description);

    /**
     * Log an action with additional context (IP, User Agent, Session)
     */
    void logAction(AuditLog.UserType userType, Long userId, String userName,
                   AuditLog.ActionType actionType, String entityType, Long entityId,
                   String entityName, String oldValues, String newValues, String description,
                   String ipAddress, String userAgent, String sessionId);

    /**
     * Get audit logs for a specific user
     */
    List<AuditLog> getAuditLogsByUser(AuditLog.UserType userType, Long userId);

    /**
     * Get audit logs for a specific user with pagination
     */
    Page<AuditLog> getAuditLogsByUser(AuditLog.UserType userType, Long userId, Pageable pageable);

    /**
     * Get audit logs for a specific entity
     */
    List<AuditLog> getAuditLogsByEntity(String entityType, Long entityId);

    /**
     * Get audit logs for a specific entity with pagination
     */
    Page<AuditLog> getAuditLogsByEntity(String entityType, Long entityId, Pageable pageable);

    /**
     * Get audit logs by action type
     */
    List<AuditLog> getAuditLogsByActionType(AuditLog.ActionType actionType);

    /**
     * Get audit logs by action type with pagination
     */
    Page<AuditLog> getAuditLogsByActionType(AuditLog.ActionType actionType, Pageable pageable);

    /**
     * Get audit logs within a date range
     */
    List<AuditLog> getAuditLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Get audit logs within a date range with pagination
     */
    Page<AuditLog> getAuditLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    /**
     * Get recent activities for a user
     */
    List<AuditLog> getRecentActivitiesByUser(AuditLog.UserType userType, Long userId, int limit);

    /**
     * Get all audit logs with pagination
     */
    Page<AuditLog> getAllAuditLogs(Pageable pageable);

    /**
     * Get audit log statistics
     */
    long getAuditLogCountByUser(AuditLog.UserType userType, Long userId);
    long getAuditLogCountByActionType(AuditLog.ActionType actionType);
    long getAuditLogCountByEntity(String entityType, Long entityId);
    long getAuditLogCountByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Get audit logs by session ID
     */
    List<AuditLog> getAuditLogsBySessionId(String sessionId);

    /**
     * Get audit logs by IP address
     */
    List<AuditLog> getAuditLogsByIpAddress(String ipAddress);

    /**
     * Helper method to log admin action
     */
    void logAdminAction(AuditLog.ActionType actionType, String entityType, Long entityId, String entityName, String description, Long adminId, String adminName);

    /**
     * Helper method to log customer action
     */
    void logCustomerAction(AuditLog.ActionType actionType, String entityType, Long entityId, String entityName, String description, Long customerId, String customerName);

    /**
     * Helper method to log admin action with old/new values
     */
    void logAdminActionWithValues(AuditLog.ActionType actionType, String entityType, Long entityId, String entityName, Object oldValues, Object newValues, String description, Long adminId, String adminName);

    /**
     * Helper method to log customer action with old/new values
     */
    void logCustomerActionWithValues(AuditLog.ActionType actionType, String entityType, Long entityId, String entityName, Object oldValues, Object newValues, String description, Long customerId, String customerName);

    /**
     * Helper method to log user action
     */
    void logUserAction(AuditLog.ActionType actionType, String entityType, Long entityId, String entityName, String description, Long userId, String userName);

    /**
     * Helper method to convert object to JSON string
     */
    String objectToJson(Object obj);
}
