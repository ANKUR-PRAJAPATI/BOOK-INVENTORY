package com.inventory.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank(message = "Action is required")
    @Column(name = "action", nullable = false)
    private String action;

    @NotBlank(message = "Entity type is required")
    @Column(name = "entity_type", nullable = false)
    private String entityType;

    @Column(name = "entity_id")
    private Long entityId;

    @Column(name = "old_values", columnDefinition = "TEXT")
    private String oldValues;

    @Column(name = "new_values", columnDefinition = "TEXT")
    private String newValues;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum AuditAction {
        CREATE,      // Entity created
        UPDATE,      // Entity updated
        DELETE,      // Entity deleted
        BORROW,      // Book borrowed
        RETURN,      // Book returned
        RESERVE,     // Book reserved
        LOGIN,       // User login
        LOGOUT,      // User logout
        BULK_IMPORT, // Bulk data import
        BULK_EXPORT  // Bulk data export
    }

    // Constructors
    public AuditLog() {}

    public AuditLog(User user, String action, String entityType, Long entityId) {
        this.user = user;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
    }

    public AuditLog(User user, String action, String entityType, Long entityId,
                   String oldValues, String newValues, String ipAddress, String userAgent) {
        this.user = user;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.oldValues = oldValues;
        this.newValues = newValues;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Helper methods
    public boolean isCreateAction() {
        return AuditAction.CREATE.name().equals(action);
    }

    public boolean isUpdateAction() {
        return AuditAction.UPDATE.name().equals(action);
    }

    public boolean isDeleteAction() {
        return AuditAction.DELETE.name().equals(action);
    }

    public boolean isBorrowAction() {
        return AuditAction.BORROW.name().equals(action);
    }

    public boolean isReturnAction() {
        return AuditAction.RETURN.name().equals(action);
    }

    public boolean isLoginAction() {
        return AuditAction.LOGIN.name().equals(action);
    }

    public boolean isLogoutAction() {
        return AuditAction.LOGOUT.name().equals(action);
    }

    public String getDescription() {
        return String.format("%s %s ID: %s by %s",
            action, entityType, entityId, user.getFullName());
    }
}
