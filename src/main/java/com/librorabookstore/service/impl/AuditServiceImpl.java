package com.librorabookstore.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.librorabookstore.model.AuditLog;
import com.librorabookstore.repository.AuditLogRepository;
import com.librorabookstore.service.AuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    @Autowired
    public AuditServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public void logAction(AuditLog auditLog) {
        auditLogRepository.save(auditLog);
    }

    @Override
    public void logAction(AuditLog.UserType userType, Long userId, String userName,
                         AuditLog.ActionType actionType, String entityType, Long entityId,
                         String entityName, String description) {
        try {
            AuditLog auditLog = new AuditLog.Builder()
                    .userType(userType)
                    .userId(userId)
                    .userName(userName)
                    .actionType(actionType)
                    .entityType(entityType)
                    .entityId(entityId)
                    .entityName(entityName)
                    .description(description)
                    .build();

            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            // Log the error but don't fail the main operation
            System.err.println("Failed to log audit action: " + e.getMessage());
            // Optionally, you could log to a file or use a proper logging framework
        }
    }

    @Override
    public void logAction(AuditLog.UserType userType, Long userId, String userName,
                         AuditLog.ActionType actionType, String entityType, Long entityId,
                         String entityName, String oldValues, String newValues, String description) {
        try {
            AuditLog auditLog = new AuditLog.Builder()
                    .userType(userType)
                    .userId(userId)
                    .userName(userName)
                    .actionType(actionType)
                    .entityType(entityType)
                    .entityId(entityId)
                    .entityName(entityName)
                    .oldValues(oldValues)
                    .newValues(newValues)
                    .description(description)
                    .build();

            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            // Log the error but don't fail the main operation
            System.err.println("Failed to log audit action: " + e.getMessage());
        }
    }

    @Override
    public void logAction(AuditLog.UserType userType, Long userId, String userName,
                         AuditLog.ActionType actionType, String entityType, Long entityId,
                         String entityName, String oldValues, String newValues, String description,
                         String ipAddress, String userAgent, String sessionId) {
        try {
            AuditLog auditLog = new AuditLog.Builder()
                    .userType(userType)
                    .userId(userId)
                    .userName(userName)
                    .actionType(actionType)
                    .entityType(entityType)
                    .entityId(entityId)
                    .entityName(entityName)
                    .oldValues(oldValues)
                    .newValues(newValues)
                    .description(description)
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .sessionId(sessionId)
                    .build();

            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            // Log the error but don't fail the main operation
            System.err.println("Failed to log audit action: " + e.getMessage());
        }
    }

    @Override
    public List<AuditLog> getAuditLogsByUser(AuditLog.UserType userType, Long userId) {
        return auditLogRepository.findByUserTypeAndUserId(userType, userId);
    }

    @Override
    public Page<AuditLog> getAuditLogsByUser(AuditLog.UserType userType, Long userId, Pageable pageable) {
        return auditLogRepository.findByUserTypeAndUserId(userType, userId, pageable);
    }

    @Override
    public List<AuditLog> getAuditLogsByEntity(String entityType, Long entityId) {
        return auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId);
    }

    @Override
    public Page<AuditLog> getAuditLogsByEntity(String entityType, Long entityId, Pageable pageable) {
        return auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId, pageable);
    }

    @Override
    public List<AuditLog> getAuditLogsByActionType(AuditLog.ActionType actionType) {
        return auditLogRepository.findByActionType(actionType);
    }

    @Override
    public Page<AuditLog> getAuditLogsByActionType(AuditLog.ActionType actionType, Pageable pageable) {
        return auditLogRepository.findByActionType(actionType, pageable);
    }

    @Override
    public List<AuditLog> getAuditLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return auditLogRepository.findByCreatedAtBetween(startDate, endDate);
    }

    @Override
    public Page<AuditLog> getAuditLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        return auditLogRepository.findActivitiesInDateRange(startDate, endDate, pageable);
    }

    @Override
    public List<AuditLog> getRecentActivitiesByUser(AuditLog.UserType userType, Long userId, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return auditLogRepository.findRecentActivitiesByUser(userType, userId, pageable);
    }

    @Override
    public Page<AuditLog> getAllAuditLogs(Pageable pageable) {
        return auditLogRepository.findAll(pageable);
    }

    @Override
    public long getAuditLogCountByUser(AuditLog.UserType userType, Long userId) {
        return auditLogRepository.countByUserTypeAndUserId(userType, userId);
    }

    @Override
    public long getAuditLogCountByActionType(AuditLog.ActionType actionType) {
        return auditLogRepository.countByActionType(actionType);
    }

    @Override
    public long getAuditLogCountByEntity(String entityType, Long entityId) {
        return auditLogRepository.countByEntityTypeAndEntityId(entityType, entityId);
    }

    @Override
    public long getAuditLogCountByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return auditLogRepository.countByCreatedAtBetween(startDate, endDate);
    }

    @Override
    public List<AuditLog> getAuditLogsBySessionId(String sessionId) {
        return auditLogRepository.findBySessionId(sessionId);
    }

    @Override
    public List<AuditLog> getAuditLogsByIpAddress(String ipAddress) {
        return auditLogRepository.findByIpAddress(ipAddress);
    }

    @Override
    public void logAdminAction(AuditLog.ActionType actionType, String entityType, Long entityId, String entityName, String description, Long adminId, String adminName) {
        logAction(AuditLog.UserType.ADMIN, adminId, adminName, actionType, entityType, entityId, entityName, description);
    }

    @Override
    public void logCustomerAction(AuditLog.ActionType actionType, String entityType, Long entityId, String entityName, String description, Long customerId, String customerName) {
        logAction(AuditLog.UserType.CUSTOMER, customerId, customerName, actionType, entityType, entityId, entityName, description);
    }

    @Override
    public void logAdminActionWithValues(AuditLog.ActionType actionType, String entityType, Long entityId, String entityName, Object oldValues, Object newValues, String description, Long adminId, String adminName) {
        logAction(AuditLog.UserType.ADMIN, adminId, adminName, actionType, entityType, entityId, entityName,
                 objectToJson(oldValues), objectToJson(newValues), description);
    }

    @Override
    public void logCustomerActionWithValues(AuditLog.ActionType actionType, String entityType, Long entityId, String entityName, Object oldValues, Object newValues, String description, Long customerId, String customerName) {
        logAction(AuditLog.UserType.CUSTOMER, customerId, customerName, actionType, entityType, entityId, entityName,
                 objectToJson(oldValues), objectToJson(newValues), description);
    }

    @Override
    public void logUserAction(AuditLog.ActionType actionType, String entityType, Long entityId, String entityName, String description, Long userId, String userName) {
        logAction(AuditLog.UserType.ADMIN, userId, userName, actionType, entityType, entityId, entityName, description);
    }

    @Override
    public String objectToJson(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            // Return a simple string representation instead of an error message
            return obj.toString();
        }
    }
}
