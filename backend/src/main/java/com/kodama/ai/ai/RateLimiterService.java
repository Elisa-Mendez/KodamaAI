package com.kodama.ai.ai;

import com.kodama.ai.config.ChatProperties;
import com.kodama.ai.exception.RateLimitExceededException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimiterService {

    private static final long WINDOW_SECONDS = 60L;

    private final ChatProperties chatProperties;
    private final Map<String, Deque<Instant>> requestTimestamps = new ConcurrentHashMap<>();

    public RateLimiterService(ChatProperties chatProperties) {
        this.chatProperties = chatProperties;
    }

    public void checkLimit(String clientKey) {
        String key = (clientKey == null || clientKey.isBlank()) ? "anonymous" : clientKey;
        int maxRequests = Math.max(1, chatProperties.getRateLimitPerMinute());
        Instant now = Instant.now();
        Instant cutoff = now.minusSeconds(WINDOW_SECONDS);

        Deque<Instant> timestamps = requestTimestamps.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && timestamps.peekFirst().isBefore(cutoff)) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= maxRequests) {
                throw new RateLimitExceededException(
                        "Has enviado demasiados mensajes en poco tiempo. Por favor espera un momento antes de continuar."
                );
            }
            timestamps.addLast(now);
        }
    }
}
