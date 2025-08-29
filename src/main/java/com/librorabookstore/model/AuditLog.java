package com.librorabookstore.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_log")
public class AuditLog {

    public enum UserType {
        ADMIN,
        CUSTOMER
    }

    public enum ActionType {
        CREATE,
        UPDATE,
        DELETE,
        VIEW,
        LOGIN,
        LOGOUT
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "User type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "user_type", nullable = false)
    private UserType userType;

    @NotNull(message = "User ID is required")
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @NotBlank(message = "User name is required")
    @Size(max = 100, message = "User name must be less than 100 characters")
    @Column(name = "user_name", nullable = false)
    private String userName;

    @NotNull(message = "Action type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false)
    private ActionType actionType;

    @NotBlank(message = "Entity type is required")
    @Size(max = 50, message = "Entity type must be less than 50 characters")
    @Column(name = "entity_type", nullable = false)
    private String entityType;

    @Column(name = "entity_id")
    private Long entityId;

    @Size(max = 200, message = "Entity name must be less than 200 characters")
    @Column(name = "entity_name")
    private String entityName;

    @Column(name = "old_values", columnDefinition = "JSON")
    private String oldValues;

    @Column(name = "new_values", columnDefinition = "JSON")
    private String newValues;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Size(max = 45, message = "IP address must be less than 45 characters")
    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;

    @Size(max = 100, message = "Session ID must be less than 100 characters")
    @Column(name = "session_id")
    private String sessionId;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Constructors
    public AuditLog() {}

    public AuditLog(UserType userType, Long userId, String userName, ActionType actionType,
                   String entityType, Long entityId, String entityName) {
        this.userType = userType;
        this.userId = userId;
        this.userName = userName;
        this.actionType = actionType;
        this.entityType = entityType;
        this.entityId = entityId;
        this.entityName = entityName;
        this.createdAt = LocalDateTime.now();
    }

    // Builder pattern for easier construction
    public static class Builder {
        private AuditLog auditLog;

        public Builder() {
            this.auditLog = new AuditLog();
            this.auditLog.createdAt = LocalDateTime.now();
        }

        public Builder userType(UserType userType) {
            auditLog.userType = userType;
            return this;
        }

        public Builder userId(Long userId) {
            auditLog.userId = userId;
            return this;
        }

        public Builder userName(String userName) {
            auditLog.userName = userName;
            return this;
        }

        public Builder actionType(ActionType actionType) {
            auditLog.actionType = actionType;
            return this;
        }

        public Builder entityType(String entityType) {
            auditLog.entityType = entityType;
            return this;
        }

        public Builder entityId(Long entityId) {
            auditLog.entityId = entityId;
            return this;
        }

        public Builder entityName(String entityName) {
            auditLog.entityName = entityName;
            return this;
        }

        public Builder oldValues(String oldValues) {
            auditLog.oldValues = oldValues;
            return this;
        }

        public Builder newValues(String newValues) {
            auditLog.newValues = newValues;
            return this;
        }

        public Builder description(String description) {
            auditLog.description = description;
            return this;
        }

        public Builder ipAddress(String ipAddress) {
            auditLog.ipAddress = ipAddress;
            return this;
        }

        public Builder userAgent(String userAgent) {
            auditLog.userAgent = userAgent;
            return this;
        }

        public Builder sessionId(String sessionId) {
            auditLog.sessionId = sessionId;
            return this;
        }

        public AuditLog build() {
            return auditLog;
        }
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UserType getUserType() {
        return userType;
    }

    public void setUserType(UserType userType) {
        this.userType = userType;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public ActionType getActionType() {
        return actionType;
    }

    public void setActionType(ActionType actionType) {
        this.actionType = actionType;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public Long getEntityId() {
        return entityId;
    }

    public void setEntityId(Long entityId) {
        this.entityId = entityId;
    }

    public String getEntityName() {
        return entityName;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public String getOldValues() {
        return oldValues;
    }

    public void setOldValues(String oldValues) {
        this.oldValues = oldValues;
    }

    public String getNewValues() {
        return newValues;
    }

    public void setNewValues(String newValues) {
        this.newValues = newValues;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "AuditLog{" +
                "id=" + id +
                ", userType=" + userType +
                ", userId=" + userId +
                ", userName='" + userName + '\'' +
                ", actionType=" + actionType +
                ", entityType='" + entityType + '\'' +
                ", entityId=" + entityId +
                ", entityName='" + entityName + '\'' +
                ", description='" + description + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
