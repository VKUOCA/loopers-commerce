package com.loopers.support.guard;

import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Idempotency-Key 처리 (AI 중복 호출 방지)
 * - 같은 키 + 같은 내용: 첫 성공 결과를 그대로 다시 반환
 * - 같은 키가 처리 중이거나 내용이 다르면 409 DUPLICATE_REQUEST
 * - 실패(예외)는 저장하지 않음 → 같은 키로 재시도 가능
 */
@Component
public class IdempotencyStore {

    private static final Duration TTL = Duration.ofHours(24);

    private static final class Entry {
        private final String fingerprint;
        private final long createdAt = System.currentTimeMillis();
        private volatile Object result;

        private Entry(String fingerprint) {
            this.fingerprint = fingerprint;
        }
    }

    private final Map<String, Entry> entries = new ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    public <T> T execute(String key, String fingerprint, Supplier<T> action) {
        if (key == null || key.isBlank()) {
            return action.get();
        }
        Entry fresh = new Entry(fingerprint);
        Entry existing = entries.putIfAbsent(key, fresh);
        if (existing != null) {
            if (existing.result == null || !Objects.equals(existing.fingerprint, fingerprint)) {
                throw new CoreException(ErrorType.DUPLICATE_REQUEST);
            }
            return (T) existing.result;
        }
        try {
            T result = action.get();
            fresh.result = result;
            return result;
        } catch (RuntimeException e) {
            entries.remove(key, fresh);
            throw e;
        }
    }

    @Scheduled(fixedDelay = 600_000)
    void cleanup() {
        long now = System.currentTimeMillis();
        entries.entrySet().removeIf(e -> now - e.getValue().createdAt > TTL.toMillis());
    }
}
