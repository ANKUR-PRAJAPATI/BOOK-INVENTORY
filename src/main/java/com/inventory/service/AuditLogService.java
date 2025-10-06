package com.inventory.service;

import com.inventory.entity.AuditLog;
import com.inventory.entity.User;
import com.inventory.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class AuditLogService {

    @Autowired
    private AuditLogRepository auditLogRepository;

    public void logAction(User user, String action, String entityType, Long entityId) {
        AuditLog auditLog = new AuditLog(user, action, entityType, entityId);
        auditLogRepository.save(auditLog);
    }

    public void logActionWithDetails(User user, String action, String entityType, Long entityId,
                                   String oldValues, String newValues, String ipAddress, String userAgent) {
        AuditLog auditLog = new AuditLog(user, action, entityType, entityId,
                oldValues, newValues, ipAddress, userAgent);
        auditLogRepository.save(auditLog);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getAllAuditLogs() {
        return auditLogRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsByUser(Long userId) {
        return auditLogRepository.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsByEntity(String entityType, Long entityId) {
        return auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsByAction(String action) {
        return auditLogRepository.findByAction(action);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsInDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return auditLogRepository.findInDateRange(startDate, endDate);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getRecentAuditLogs(int limit) {
        return auditLogRepository.findRecentLogs(limit);
    }

    @Transactional(readOnly = true)
    public long getTotalAuditLogs() {
        return auditLogRepository.count();
    }

    @Transactional(readOnly = true)
    public List<AuditLog> searchAuditLogs(String keyword) {
        return auditLogRepository.searchAuditLogs(keyword);
    }

    @Transactional(readOnly = true)
    public List<Object[]> getActivityTrends(LocalDateTime startDate, LocalDateTime endDate) {
        return auditLogRepository.getActivityTrends(startDate, endDate);
    }

    @Transactional(readOnly = true)
    public List<Object[]> getMostActiveUsers(LocalDateTime startDate, LocalDateTime endDate) {
        return auditLogRepository.getMostActiveUsers(startDate, endDate);
    }

    @Transactional(readOnly = true)
    public List<Object[]> getActionDistribution(String action) {
        return auditLogRepository.getActionDistribution(action);
    }
}
