package com.companyname.url.shortener.dto;

import java.time.Instant;

public class UrlMetadataResponse {
    
    private String code;
    private String longUrl;
    private Instant createdAt;
    private Long hitCount;
    private Instant expiresAt;
    
    public UrlMetadataResponse() {}
    
    public UrlMetadataResponse(String code, String longUrl, Instant createdAt, Long hitCount, Instant expiresAt) {
        this.code = code;
        this.longUrl = longUrl;
        this.createdAt = createdAt;
        this.hitCount = hitCount;
        this.expiresAt = expiresAt;
    }
    
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    
    public String getLongUrl() { return longUrl; }
    public void setLongUrl(String longUrl) { this.longUrl = longUrl; }
    
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    
    public Long getHitCount() { return hitCount; }
    public void setHitCount(Long hitCount) { this.hitCount = hitCount; }
    
    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
}