package com.linkflow.linkflow;

import java.time.LocalDateTime;

public class UrlAnalyticsResponse {

    private String shortCode;
    private String originalUrl;
    private Long clickCount;
    private LocalDateTime createdAt;
    private LocalDateTime lastClickedAt;

    public UrlAnalyticsResponse(
            String shortCode,
            String originalUrl,
            Long clickCount,
            LocalDateTime createdAt,
            LocalDateTime lastClickedAt) {

        this.shortCode = shortCode;
        this.originalUrl = originalUrl;
        this.clickCount = clickCount;
        this.createdAt = createdAt;
        this.lastClickedAt = lastClickedAt;
    }

    public String getShortCode() {
        return shortCode;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public Long getClickCount() {
        return clickCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getLastClickedAt() {
        return lastClickedAt;
    }
}
