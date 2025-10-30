package com.companyname.url.shortener.service;

import org.junit.jupiter.api.Test;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

class RateLimitServiceTest {
    
    @Test
    void shouldAllowRequestsWithinLimit() {
        RateLimitService service = new RateLimitService(5, 5, Duration.ofMinutes(1));
        String ip = "192.168.1.1";
        
        for (int i = 0; i < 5; i++) {
            assertTrue(service.tryConsume(ip));
        }
    }
    
    @Test
    void shouldRejectRequestsExceedingLimit() {
        RateLimitService service = new RateLimitService(2, 2, Duration.ofMinutes(1));
        String ip = "192.168.1.2";
        
        assertTrue(service.tryConsume(ip));
        assertTrue(service.tryConsume(ip));
        assertFalse(service.tryConsume(ip));
    }
    
    @Test
    void shouldHandleDifferentIpsSeparately() {
        RateLimitService service = new RateLimitService(1, 1, Duration.ofMinutes(1));
        
        assertTrue(service.tryConsume("192.168.1.1"));
        assertTrue(service.tryConsume("192.168.1.2"));
        
        assertFalse(service.tryConsume("192.168.1.1"));
        assertFalse(service.tryConsume("192.168.1.2"));
    }
}