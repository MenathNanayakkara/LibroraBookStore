package com.librorabookstore.repository;

import com.librorabookstore.model.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    // Find audit logs by user type and user ID
    List<AuditLog> findByUserTypeAndUserId(AuditLog.UserType userType, Long userId);

    // Find audit logs by action type
    List<AuditLog> findByActionType(AuditLog.ActionType actionType);

    // Find audit logs by entity type and entity ID
    List<AuditLog> findByEntityTypeAndEntityId(String entityType, Long entityId);

    // Find audit logs by user type, user ID and action type
    List<AuditLog> findByUserTypeAndUserIdAndActionType(AuditLog.UserType userType, Long userId, AuditLog.ActionType actionType);

    // Find audit logs within a date range
    List<AuditLog> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    // Find audit logs by user type and date range
    List<AuditLog> findByUserTypeAndCreatedAtBetween(AuditLog.UserType userType, LocalDateTime startDate, LocalDateTime endDate);

    // Paginated queries for better performance
    Page<AuditLog> findByUserTypeAndUserId(AuditLog.UserType userType, Long userId, Pageable pageable);

    Page<AuditLog> findByActionType(AuditLog.ActionType actionType, Pageable pageable);

    Page<AuditLog> findByEntityTypeAndEntityId(String entityType, Long entityId, Pageable pageable);

    Page<AuditLog> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    // Custom query to find recent activities by user
    @Query("SELECT al FROM AuditLog al WHERE al.userType = :userType AND al.userId = :userId ORDER BY al.createdAt DESC")
    List<AuditLog> findRecentActivitiesByUser(@Param("userType") AuditLog.UserType userType, @Param("userId") Long userId, Pageable pageable);

    // Custom query to find audit logs for a specific entity with pagination
    @Query("SELECT al FROM AuditLog al WHERE al.entityType = :entityType AND al.entityId = :entityId ORDER BY al.createdAt DESC")
    Page<AuditLog> findEntityHistory(@Param("entityType") String entityType, @Param("entityId") Long entityId, Pageable pageable);

    // Custom query to find all activities in a date range with pagination
    @Query("SELECT al FROM AuditLog al WHERE al.createdAt BETWEEN :startDate AND :endDate ORDER BY al.createdAt DESC")
    Page<AuditLog> findActivitiesInDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate, Pageable pageable);

    // Count queries for statistics
    long countByUserTypeAndUserId(AuditLog.UserType userType, Long userId);

    long countByActionType(AuditLog.ActionType actionType);

    long countByEntityTypeAndEntityId(String entityType, Long entityId);

    long countByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    // Find audit logs by session ID
    List<AuditLog> findBySessionId(String sessionId);

    // Find audit logs by IP address
    List<AuditLog> findByIpAddress(String ipAddress);
}
