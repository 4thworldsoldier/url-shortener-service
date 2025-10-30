package com.companyname.url.shortener.controller;

import com.companyname.url.shortener.service.UrlService;
import com.companyname.url.shortener.service.RateLimitService;
import com.companyname.url.shortener.config.RateLimitInterceptor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.Optional;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RedirectController.class)
class RedirectControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private UrlService urlService;
    
    @MockBean
    private RateLimitService rateLimitService;
    
    @MockBean
    private RateLimitInterceptor rateLimitInterceptor;
    
    @Test
    void shouldRedirectToLongUrl() throws Exception {
        String code = "abc123";
        String longUrl = "https://example.com";
        
        when(urlService.getLongUrl(code)).thenReturn(Optional.of(longUrl));
        
        mockMvc.perform(get("/r/" + code))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", longUrl));
    }
    
    @Test
    void shouldReturn404ForInvalidCode() throws Exception {
        String code = "invalid";
        
        when(urlService.getLongUrl(code)).thenReturn(Optional.empty());
        
        mockMvc.perform(get("/r/" + code))
                .andExpect(status().isNotFound());
    }
}