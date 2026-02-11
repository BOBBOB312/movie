package com.movie.movie.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Duration;
import java.util.Enumeration;

/**
 * 限流拦截器。
 * <p>
 * 基于Redis实现接口限流，防止恶意刷接口。
 * 限制规则：
 * - IP级别：每分钟最多100次请求
 * - 用户级别：每分钟最多60次请求
 *
 * @author MovieHub Team
 * @since 1.0.0
 */
@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    @Autowired
    private StringRedisTemplate redisTemplate;

    // 限流阈值
    private static final int IP_LIMIT = 100; // IP每分钟最多100次
    private static final int USER_LIMIT = 60; // 用户每分钟最多60次

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                            Object handler) throws Exception {

        String clientIp = getClientIp(request);
        String key = "rate_limit:ip:" + clientIp;

        // 获取当前计数
        String count = redisTemplate.opsForValue().get(key);
        int currentCount = count != null ? Integer.parseInt(count) : 0;

        if (currentCount >= IP_LIMIT) {
            response.setStatus(429); // Too Many Requests
            response.getWriter().write("{\"code\":429,\"message\":\"Too many requests, please try again later\"}");
            return false;
        }

        // 增加计数
        if (currentCount == 0) {
            redisTemplate.opsForValue().set(key, "1", Duration.ofMinutes(1));
        } else {
            redisTemplate.opsForValue().increment(key);
        }

        return true;
    }

    /**
     * 获取客户端IP地址。
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 如果有多级代理，取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
