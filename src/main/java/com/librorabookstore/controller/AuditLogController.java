package com.librorabookstore.controller;

import com.librorabookstore.model.AuditLog;
import com.librorabookstore.service.AuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/admin/audit-logs")
public class AuditLogController {

    @Autowired
    private AuditService auditService;

    @GetMapping
    public String getAuditLogs(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "20") int size,
                               @RequestParam(required = false) String userType,
                               @RequestParam(required = false) String actionType,
                               @RequestParam(required = false) String entityType,
                               @RequestParam(required = false) String startDate,
                               @RequestParam(required = false) String endDate,
                               Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<AuditLog> auditLogs;

        // Apply filters
        if (userType != null && !userType.isEmpty()) {
            AuditLog.UserType type = AuditLog.UserType.valueOf(userType.toUpperCase());
            auditLogs = auditService.getAuditLogsByUser(type, null, pageable);
        } else if (actionType != null && !actionType.isEmpty()) {
            AuditLog.ActionType action = AuditLog.ActionType.valueOf(actionType.toUpperCase());
            auditLogs = auditService.getAuditLogsByActionType(action, pageable);
        } else if (entityType != null && !entityType.isEmpty()) {
            auditLogs = auditService.getAuditLogsByEntity(entityType, null, pageable);
        } else if (startDate != null && endDate != null && !startDate.isEmpty() && !endDate.isEmpty()) {
            LocalDateTime start = LocalDateTime.parse(startDate + "T00:00:00");
            LocalDateTime end = LocalDateTime.parse(endDate + "T23:59:59");
            auditLogs = auditService.getAuditLogsByDateRange(start, end, pageable);
        } else {
            auditLogs = auditService.getAllAuditLogs(pageable);
        }

        model.addAttribute("auditLogs", auditLogs);
        model.addAttribute("userTypes", AuditLog.UserType.values());
        model.addAttribute("actionTypes", AuditLog.ActionType.values());
        model.addAttribute("entityTypes", List.of("admin", "customer", "book", "order", "promotion", "support_ticket"));

        // Add filter values for form
        model.addAttribute("selectedUserType", userType);
        model.addAttribute("selectedActionType", actionType);
        model.addAttribute("selectedEntityType", entityType);
        model.addAttribute("selectedStartDate", startDate);
        model.addAttribute("selectedEndDate", endDate);

        return "admin/audit-logs";
    }

    @GetMapping("/user/{userType}/{userId}")
    public String getUserAuditLogs(@PathVariable String userType,
                                   @PathVariable Long userId,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "20") int size,
                                   Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        AuditLog.UserType type = AuditLog.UserType.valueOf(userType.toUpperCase());

        Page<AuditLog> auditLogs = auditService.getAuditLogsByUser(type, userId, pageable);

        model.addAttribute("auditLogs", auditLogs);
        model.addAttribute("userType", userType);
        model.addAttribute("userId", userId);

        return "admin/user-audit-logs";
    }

    @GetMapping("/entity/{entityType}/{entityId}")
    public String getEntityAuditLogs(@PathVariable String entityType,
                                     @PathVariable Long entityId,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "20") int size,
                                     Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<AuditLog> auditLogs = auditService.getAuditLogsByEntity(entityType, entityId, pageable);

        model.addAttribute("auditLogs", auditLogs);
        model.addAttribute("entityType", entityType);
        model.addAttribute("entityId", entityId);

        return "admin/entity-audit-logs";
    }

    @GetMapping("/stats")
    @ResponseBody
    public Object getAuditLogStats() {
        return new Object() {
            public final long totalLogs = auditService.getAuditLogCountByDateRange(LocalDateTime.now().minusDays(30), LocalDateTime.now());
            public final long adminLogs = auditService.getAuditLogCountByUser(AuditLog.UserType.ADMIN, null);
            public final long customerLogs = auditService.getAuditLogCountByUser(AuditLog.UserType.CUSTOMER, null);
            public final long createLogs = auditService.getAuditLogCountByActionType(AuditLog.ActionType.CREATE);
            public final long updateLogs = auditService.getAuditLogCountByActionType(AuditLog.ActionType.UPDATE);
            public final long deleteLogs = auditService.getAuditLogCountByActionType(AuditLog.ActionType.DELETE);
        };
    }
}
