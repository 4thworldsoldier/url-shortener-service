package com.companyname.url.shortener.controller;

import com.companyname.url.shortener.entity.UrlMapping;
import com.companyname.url.shortener.service.UrlService;
import com.companyname.url.shortener.service.RateLimitService;
import com.companyname.url.shortener.config.RateLimitInterceptor;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.time.Instant;
import java.util.Optional;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UrlController.class)
class UrlControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private UrlService urlService;
    
    @MockBean
    private RateLimitService rateLimitService;
    
    @MockBean
    private RateLimitInterceptor rateLimitInterceptor;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    void shouldCreateShortUrl() throws Exception {
        String longUrl = "https://example.com";
        String code = "abc123";
        UrlMapping mapping = new UrlMapping(code, longUrl);
        
        when(urlService.createShortUrl(longUrl)).thenReturn(mapping);
        when(urlService.buildShortUrl(code)).thenReturn("http://localhost:8080/r/" + code);
        
        mockMvc.perform(post("/api/urls")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"longUrl\":\"" + longUrl + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(code))
                .andExpect(jsonPath("$.shortUrl").value("http://localhost:8080/r/" + code));
    }
    
    @Test
    void shouldReturnBadRequestForInvalidUrl() throws Exception {
        mockMvc.perform(post("/api/urls")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"longUrl\":\"invalid-url\"}"))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void shouldReturnUrlMetadata() throws Exception {
        String code = "abc123";
        UrlMapping mapping = new UrlMapping(code, "https://example.com");
        mapping.setHitCount(5L);
        
        when(urlService.getUrlMetadata(code)).thenReturn(Optional.of(mapping));
        
        mockMvc.perform(get("/api/urls/" + code))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(code))
                .andExpect(jsonPath("$.longUrl").value("https://example.com"))
                .andExpect(jsonPath("$.hitCount").value(5));
    }
    
    @Test
    void shouldReturn404ForUnknownCode() throws Exception {
        String code = "unknown";
        
        when(urlService.getUrlMetadata(code)).thenReturn(Optional.empty());
        
        mockMvc.perform(get("/api/urls/" + code))
                .andExpect(status().isNotFound());
    }
}