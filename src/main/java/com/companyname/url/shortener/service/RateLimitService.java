package com.companyname.url.shortener.service;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimitService {
    
    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();
    private final int capacity;
    private final int refillTokens;
    private final Duration refillDuration;
    
    public RateLimitService(@Value("${app.rate-limit.capacity:10}") int capacity,
                           @Value("${app.rate-limit.refill-tokens:10}") int refillTokens,
                           @Value("${app.rate-limit.refill-duration:PT1M}") Duration refillDuration) {
        this.capacity = capacity;
        this.refillTokens = refillTokens;
        this.refillDuration = refillDuration;
    }
    
    public boolean tryConsume(String key) {
        return getBucket(key).tryConsume(1);
    }
    
    private Bucket getBucket(String key) {
        return buckets.computeIfAbsent(key, k -> createBucket());
    }
    
    private Bucket createBucket() {
        Bandwidth limit = Bandwidth.classic(capacity, Refill.intervally(refillTokens, refillDuration));
        return Bucket.builder().addLimit(limit).build();
    }
}