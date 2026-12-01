package com.linkflow.linkflow;

import java.time.LocalDateTime;

public class MyUrlResponse {

    private String shortCode;
    private String originalUrl;
    private String shortUrl;
    private Long clickCount;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private LocalDateTime lastClickedAt;

    public MyUrlResponse(
            String shortCode,
            String originalUrl,
            String shortUrl,
            Long clickCount,
            LocalDateTime createdAt,
            LocalDateTime expiresAt,
            LocalDateTime lastClickedAt) {

        this.shortCode = shortCode;
        this.originalUrl = originalUrl;
        this.shortUrl = shortUrl;
        this.clickCount = clickCount;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.lastClickedAt = lastClickedAt;
    }

    public String getShortCode() {
        return shortCode;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public String getShortUrl() {
        return shortUrl;
    }

    public Long getClickCount() {
        return clickCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public LocalDateTime getLastClickedAt() {
        return lastClickedAt;
    }
}
