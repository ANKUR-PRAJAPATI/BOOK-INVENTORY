package com.inventory.repository;

import com.inventory.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByUserId(Long userId);

    List<AuditLog> findByEntityTypeAndEntityId(String entityType, Long entityId);

    List<AuditLog> findByAction(String action);

    @Query("SELECT al FROM AuditLog al WHERE al.createdAt BETWEEN :startDate AND :endDate ORDER BY al.createdAt DESC")
    List<AuditLog> findInDateRange(@Param("startDate") LocalDateTime startDate,
                                  @Param("endDate") LocalDateTime endDate);

    @Query("SELECT al FROM AuditLog al ORDER BY al.createdAt DESC")
    List<AuditLog> findRecentLogs(@Param("limit") int limit);

    @Query("SELECT al FROM AuditLog al WHERE al.createdAt >= :since ORDER BY al.createdAt DESC")
    List<AuditLog> findLogsSince(@Param("since") LocalDateTime since);

    @Query("SELECT al FROM AuditLog al WHERE " +
           "(LOWER(al.action) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(al.entityType) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(al.user.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(al.user.email) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<AuditLog> searchAuditLogs(@Param("keyword") String keyword);

    @Query("SELECT COUNT(al) FROM AuditLog al")
    long countTotalLogs();

    @Query("SELECT COUNT(al) FROM AuditLog al WHERE al.createdAt >= :since")
    long countLogsSince(@Param("since") LocalDateTime since);

    @Query("SELECT DATE(al.createdAt) as activityDate, COUNT(al) FROM AuditLog al " +
           "WHERE al.createdAt BETWEEN :startDate AND :endDate GROUP BY DATE(al.createdAt) " +
           "ORDER BY activityDate ASC")
    List<Object[]> getActivityTrends(@Param("startDate") LocalDateTime startDate,
                                    @Param("endDate") LocalDateTime endDate);

    @Query("SELECT al.user, COUNT(al) as activityCount FROM AuditLog al " +
           "WHERE al.createdAt BETWEEN :startDate AND :endDate " +
           "GROUP BY al.user ORDER BY activityCount DESC")
    List<Object[]> getMostActiveUsers(@Param("startDate") LocalDateTime startDate,
                                     @Param("endDate") LocalDateTime endDate);

    @Query("SELECT al.action, COUNT(al) FROM AuditLog al " +
           "WHERE (:action IS NULL OR al.action = :action) " +
           "GROUP BY al.action ORDER BY COUNT(al) DESC")
    List<Object[]> getActionDistribution(@Param("action") String action);
}
