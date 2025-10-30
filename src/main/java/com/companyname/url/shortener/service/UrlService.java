package com.companyname.url.shortener.service;

import com.companyname.url.shortener.entity.UrlMapping;
import com.companyname.url.shortener.repository.UrlMappingRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
public class UrlService {
    
    private final UrlMappingRepository repository;
    private final CodeGenerator codeGenerator;
    private final Counter redirectCounter;
    private final String baseUrl;
    
    public UrlService(UrlMappingRepository repository, CodeGenerator codeGenerator, 
                     MeterRegistry meterRegistry, @Value("${app.base-url}") String baseUrl) {
        this.repository = repository;
        this.codeGenerator = codeGenerator;
        this.baseUrl = baseUrl;
        this.redirectCounter = Counter.builder("shortener_redirect_total")
                .description("Total number of redirects")
                .register(meterRegistry);
    }
    
    @Transactional
    public UrlMapping createShortUrl(String longUrl) {
        // Check if URL already exists (idempotent)
        Optional<UrlMapping> existing = repository.findByLongUrl(longUrl);
        if (existing.isPresent()) {
            return existing.get();
        }
        
        // Generate unique code with collision handling
        String code;
        int attempts = 0;
        do {
            code = codeGenerator.generateCode();
            attempts++;
            if (attempts > 10) {
                throw new RuntimeException("Unable to generate unique code after 10 attempts");
            }
        } while (repository.findByCode(code).isPresent());
        
        UrlMapping mapping = new UrlMapping(code, longUrl);
        return repository.save(mapping);
    }
    
    @Transactional
    public Optional<String> getLongUrl(String code) {
        Optional<UrlMapping> mapping = repository.findByCode(code);
        if (mapping.isPresent()) {
            repository.incrementHitCount(code);
            redirectCounter.increment();
            return Optional.of(mapping.get().getLongUrl());
        }
        return Optional.empty();
    }
    
    public Optional<UrlMapping> getUrlMetadata(String code) {
        return repository.findByCode(code);
    }
    
    public String buildShortUrl(String code) {
        return baseUrl + "/r/" + code;
    }
}