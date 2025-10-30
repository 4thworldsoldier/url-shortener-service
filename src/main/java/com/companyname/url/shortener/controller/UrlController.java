package com.companyname.url.shortener.controller;

import com.companyname.url.shortener.dto.*;
import com.companyname.url.shortener.entity.UrlMapping;
import com.companyname.url.shortener.service.UrlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.net.URI;
import java.util.Optional;

@RestController
@RequestMapping("/api/urls")
public class UrlController {
    
    private final UrlService urlService;
    
    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }
    
    @PostMapping
    @Operation(summary = "Create short URL", description = "Creates a short URL for the given long URL")
    @ApiResponse(responseCode = "201", description = "Short URL created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid URL provided")
    public ResponseEntity<CreateUrlResponse> createShortUrl(@Valid @RequestBody CreateUrlRequest request) {
        UrlMapping mapping = urlService.createShortUrl(request.getLongUrl());
        String shortUrl = urlService.buildShortUrl(mapping.getCode());
        CreateUrlResponse response = new CreateUrlResponse(mapping.getCode(), shortUrl);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{code}")
    @Operation(summary = "Get URL metadata", description = "Retrieves metadata for a short URL")
    @ApiResponse(responseCode = "200", description = "Metadata retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Short URL not found")
    public ResponseEntity<UrlMetadataResponse> getUrlMetadata(@PathVariable String code) {
        Optional<UrlMapping> mapping = urlService.getUrlMetadata(code);
        if (mapping.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Short URL not found");
        }
        
        UrlMapping url = mapping.get();
        UrlMetadataResponse response = new UrlMetadataResponse(
            url.getCode(), url.getLongUrl(), url.getCreatedAt(), 
            url.getHitCount(), url.getExpiresAt()
        );
        return ResponseEntity.ok(response);
    }
}