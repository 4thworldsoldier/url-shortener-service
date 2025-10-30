package com.companyname.url.shortener.service;

import com.companyname.url.shortener.entity.UrlMapping;
import com.companyname.url.shortener.repository.UrlMappingRepository;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlServiceTest {
    
    @Mock
    private UrlMappingRepository repository;
    
    @Mock
    private CodeGenerator codeGenerator;
    
    private UrlService urlService;
    private MeterRegistry meterRegistry;
    
    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        urlService = new UrlService(repository, codeGenerator, meterRegistry, "http://localhost:8080");
    }
    
    @Test
    void shouldCreateNewShortUrl() {
        String longUrl = "https://example.com";
        String code = "abc123";
        
        when(repository.findByLongUrl(longUrl)).thenReturn(Optional.empty());
        when(codeGenerator.generateCode()).thenReturn(code);
        when(repository.findByCode(code)).thenReturn(Optional.empty());
        when(repository.save(any(UrlMapping.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        UrlMapping result = urlService.createShortUrl(longUrl);
        
        assertEquals(code, result.getCode());
        assertEquals(longUrl, result.getLongUrl());
        verify(repository).save(any(UrlMapping.class));
    }
    
    @Test
    void shouldReturnExistingUrlForDuplicateLongUrl() {
        String longUrl = "https://example.com";
        UrlMapping existing = new UrlMapping("abc123", longUrl);
        
        when(repository.findByLongUrl(longUrl)).thenReturn(Optional.of(existing));
        
        UrlMapping result = urlService.createShortUrl(longUrl);
        
        assertEquals(existing, result);
        verify(repository, never()).save(any());
    }
    
    @Test
    void shouldReturnLongUrlAndIncrementHitCount() {
        String code = "abc123";
        String longUrl = "https://example.com";
        UrlMapping mapping = new UrlMapping(code, longUrl);
        
        when(repository.findByCode(code)).thenReturn(Optional.of(mapping));
        
        Optional<String> result = urlService.getLongUrl(code);
        
        assertTrue(result.isPresent());
        assertEquals(longUrl, result.get());
        verify(repository).incrementHitCount(code);
    }
    
    @Test
    void shouldReturnEmptyForInvalidCode() {
        String code = "invalid";
        
        when(repository.findByCode(code)).thenReturn(Optional.empty());
        
        Optional<String> result = urlService.getLongUrl(code);
        
        assertTrue(result.isEmpty());
        verify(repository, never()).incrementHitCount(any());
    }
}