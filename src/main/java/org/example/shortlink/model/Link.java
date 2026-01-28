package org.example.shortlink.model;

import java.time.Instant;
import java.util.UUID;

public class Link {
    private String originalUrl;
    private String shortCode;
    private UUID userId;
    private int maxClicks;
    private int currentClicks = 0;
    private long ttlSeconds;
    private Instant createdAt = Instant.now();

    public Link(String originalUrl, String shortCode, UUID userId, int maxClicks, long ttlSeconds) {
        this.originalUrl = originalUrl;
        this.shortCode = shortCode;
        this.userId = userId;
        this.maxClicks = maxClicks;
        this.ttlSeconds = ttlSeconds;
    }

    public boolean isExpired() {
        return Instant.now().isAfter(createdAt.plusSeconds(ttlSeconds));
    }

    public boolean isClickLimitReached() {
        return maxClicks > 0 && currentClicks >= maxClicks;
    }

    public void incrementClicks() {
        currentClicks++;
    }

    // Getters and setters
    public String getOriginalUrl() { return originalUrl; }
    public String getShortCode() { return shortCode; }
    public UUID getUserId() { return userId; }
    public int getMaxClicks() { return maxClicks; }
    public void setMaxClicks(int maxClicks) { this.maxClicks = maxClicks; }
    public int getCurrentClicks() { return currentClicks; }
    public long getTtlSeconds() { return ttlSeconds; }
    public Instant getCreatedAt() { return createdAt; }

}