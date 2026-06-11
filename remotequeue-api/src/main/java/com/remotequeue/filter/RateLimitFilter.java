package com.remotequeue.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.time.Instant;

/**
 * Redis sliding window rate limiter.
 * Tracks requests per IP/user in a sorted set with timestamps as scores.
 */
@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final StringRedisTemplate redis;

    @Value("${app.rate-limit.authenticated-rpm:120}")
    private int authenticatedRpm;

    @Value("${app.rate-limit.anonymous-rpm:30}")
    private int anonymousRpm;

    private static final String KEY_PREFIX = "ratelimit:";
    private static final long WINDOW_MS = 60_000;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();
        if (path.startsWith("/swagger-ui") || path.startsWith("/api-docs")) {
            filterChain.doFilter(request, response);
            return;
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean authenticated = auth != null && auth.isAuthenticated()
                && !"anonymousUser".equals(auth.getPrincipal());

        String clientKey = authenticated
                ? "user:" + auth.getName()
                : "ip:" + getClientIp(request);
        int maxRequests = authenticated ? authenticatedRpm : anonymousRpm;

        String redisKey = KEY_PREFIX + clientKey;
        long now = Instant.now().toEpochMilli();
        long windowStart = now - WINDOW_MS;

        ZSetOperations<String, String> zSet = redis.opsForZSet();
        zSet.removeRangeByScore(redisKey, 0, windowStart);
        Long count = zSet.zCard(redisKey);

        if (count != null && count >= maxRequests) {
            response.setStatus(429);
            response.setContentType("application/json");
            response.setHeader("Retry-After", "60");
            response.getWriter().write(
                    "{\"success\":false,\"message\":\"Rate limit exceeded. Try again in 60 seconds.\"}");
            return;
        }

        zSet.add(redisKey, now + ":" + Math.random(), now);
        redis.expire(redisKey, java.time.Duration.ofSeconds(70));

        filterChain.doFilter(request, response);
    }

    private String getClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isEmpty()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
