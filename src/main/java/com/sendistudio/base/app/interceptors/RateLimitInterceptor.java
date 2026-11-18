package com.sendistudio.base.app.interceptors;

import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.sendistudio.base.app.annotations.RateLimited;
import com.sendistudio.base.app.handlers.exceptions.TooManyRequestsException;
import com.sendistudio.base.app.helpers.IpHelper;
import com.sendistudio.base.app.properties.SecurityProperties;
import com.sendistudio.base.data.models.UserModel;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * Fixed-window limiter for endpoints marked {@link RateLimited}. Counters live in this instance's memory: a restart
 * or a second instance starts from zero. When the service runs on more than one instance (see the scaling decision
 * in docs/_setup/project-decisions.md) replace the map with a shared store such as Redis.
 */
@Component
@RequiredArgsConstructor
public class RateLimitInterceptor implements HandlerInterceptor {

    static final int MAX_KEYS = 50_000;
    private static final int KEYS_AFTER_EVICTION = MAX_KEYS - MAX_KEYS / 10;

    private final SecurityProperties securityProperties;
    private final IpHelper ipHelper;
    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    private record Window(long startedAtMillis, int count) {
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!securityProperties.getRateLimit().isEnabled() || !(handler instanceof HandlerMethod method)) {
            return true;
        }
        RateLimited limit = findLimit(method);
        if (limit == null) {
            return true;
        }

        long windowMillis = limit.windowSeconds() * 1000;
        long now = System.currentTimeMillis();
        String key = method.getMethod().toGenericString() + '|' + caller(request);
        if (windows.size() >= MAX_KEYS && !windows.containsKey(key)) {
            makeRoom(now);
        }

        Window window = windows.merge(key, new Window(now, 1), (old, fresh) ->
                now - old.startedAtMillis() >= windowMillis ? fresh : new Window(old.startedAtMillis(), old.count() + 1));
        if (window.count() > limit.requests()) {
            long retryAfterMillis = window.startedAtMillis() + windowMillis - now;
            throw new TooManyRequestsException(Math.max(1, (retryAfterMillis + 999) / 1000));
        }
        return true;
    }

    /** Forgets every count; for tests that share one application context. */
    public void clear() {
        windows.clear();
    }

    private @Nullable RateLimited findLimit(HandlerMethod method) {
        RateLimited onMethod = AnnotatedElementUtils.findMergedAnnotation(method.getMethod(), RateLimited.class);
        return onMethod != null
                ? onMethod
                : AnnotatedElementUtils.findMergedAnnotation(method.getBeanType(), RateLimited.class);
    }

    private String caller(HttpServletRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserModel user) {
            return "user:" + user.id();
        }
        return "ip:" + ipHelper.getClientIp(request);
    }

    // drops expired windows (longest window assumed one hour); if still full, drops the oldest down to 90%
    private void makeRoom(long now) {
        windows.values().removeIf(w -> now - w.startedAtMillis() >= 3_600_000);
        int excess = windows.size() - KEYS_AFTER_EVICTION;
        if (excess > 0) {
            windows.entrySet().stream()
                    .sorted(Comparator.comparingLong(e -> e.getValue().startedAtMillis()))
                    .limit(excess)
                    .map(Map.Entry::getKey)
                    .toList()
                    .forEach(windows::remove);
        }
    }
}
