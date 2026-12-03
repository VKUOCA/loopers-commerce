package com.loopers.support.guard;

import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 단일 서버(MVP)용 고정 윈도우 요청 제한. 서버를 여러 대로 늘리면 Redis 로 교체.
 */
@Component
public class RateLimiter {

    private record Window(long startMillis, int count) {
    }

    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    public boolean tryAcquire(String key, int limit, Duration window) {
        long now = System.currentTimeMillis();
        long size = window.toMillis();
        boolean[] allowed = {false};
        windows.compute(key, (k, w) -> {
            if (w == null || now - w.startMillis() >= size) {
                allowed[0] = true;
                return new Window(now, 1);
            }
            if (w.count() < limit) {
                allowed[0] = true;
                return new Window(w.startMillis(), w.count() + 1);
            }
            return w;
        });
        return allowed[0];
    }

    public void acquireOrThrow(String key, int limit, Duration window, ErrorType errorType) {
        if (!tryAcquire(key, limit, window)) {
            throw new CoreException(errorType);
        }
    }

    @Scheduled(fixedDelay = 600_000)
    void cleanup() {
        long now = System.currentTimeMillis();
        long expire = Duration.ofHours(2).toMillis();
        windows.entrySet().removeIf(e -> now - e.getValue().startMillis() > expire);
    }
}
