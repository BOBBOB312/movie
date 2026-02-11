package com.movie.movie.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 审计日志服务。
 * <p>
 * 记录重要的业务操作，用于审计追踪。
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
@Service
public class AuditLogService {

    private static final Logger auditLog = LoggerFactory.getLogger("AUDIT_LOG");

    // 内存中的最近操作记录（实际项目中应保存到数据库）
    private final Map<String, Object> recentOperations = new ConcurrentHashMap<>();

    /**
     * 记录操作日志。
     *
     * @param userId    用户ID
     * @param action    操作类型
     * @param resource  资源类型
     * @param resourceId 资源ID
     * @param details   详细信息
     */
    public void logOperation(Long userId, String action, String resource,
                            Long resourceId, String details) {
        String logEntry = String.format(
            "[AUDIT] time=%s, userId=%d, action=%s, resource=%s, resourceId=%d, details=%s",
            LocalDateTime.now(), userId, action, resource, resourceId, details
        );

        auditLog.info(logEntry);

        // 保存到内存（限制数量）
        String key = String.format("%s:%d:%d", action, userId, System.currentTimeMillis());
        recentOperations.put(key, Map.of(
            "userId", userId,
            "action", action,
            "resource", resource,
            "resourceId", resourceId,
            "details", details,
            "timestamp", LocalDateTime.now()
        ));

        // 限制内存中记录数量
        if (recentOperations.size() > 1000) {
            recentOperations.clear();
        }
    }

    /**
     * 记录创建操作。
     */
    public void logCreate(Long userId, String resource, Long resourceId, String details) {
        logOperation(userId, "CREATE", resource, resourceId, details);
    }

    /**
     * 记录更新操作。
     */
    public void logUpdate(Long userId, String resource, Long resourceId, String details) {
        logOperation(userId, "UPDATE", resource, resourceId, details);
    }

    /**
     * 记录删除操作。
     */
    public void logDelete(Long userId, String resource, Long resourceId, String details) {
        logOperation(userId, "DELETE", resource, resourceId, details);
    }

    /**
     * 记录登录操作。
     */
    public void logLogin(Long userId, String details) {
        logOperation(userId, "LOGIN", "USER", userId, details);
    }

    /**
     * 记录评分操作。
     */
    public void logRating(Long userId, Long movieId, Integer score) {
        logOperation(userId, "RATE", "MOVIE", movieId, "score=" + score);
    }

    /**
     * 获取最近的操作记录（用于监控）。
     *
     * @return 操作记录
     */
    public Map<String, Object> getRecentOperations() {
        return new ConcurrentHashMap<>(recentOperations);
    }
}
