package com.pmaai.service;

import com.pmaai.exception.RateLimitExceededException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class RateLimitingService {

    private final int maxRequests;
    private final Duration window;
    private final Map<Long, WindowCounter> counters = new ConcurrentHashMap<>();

    public RateLimitingService(
        @Value("${app.rate-limit.ai-requests}") int maxRequests,
        @Value("${app.rate-limit.window-minutes}") long windowMinutes
    ) {
        this.maxRequests = maxRequests;
        this.window = Duration.ofMinutes(windowMinutes);
    }

    public void validateAiQuota(Long userId) {
        WindowCounter counter = counters.compute(userId, (key, existing) -> {
            Instant now = Instant.now();
            if (existing == null || existing.windowStarted.plus(window).isBefore(now)) {
                return new WindowCounter(now, new AtomicInteger(1));
            }
            existing.count.incrementAndGet();
            return existing;
        });

        if (counter.count.get() > maxRequests) {
            throw new RateLimitExceededException("AI query rate limit exceeded. Try again later.");
        }
    }

    private record WindowCounter(Instant windowStarted, AtomicInteger count) {
    }
}
