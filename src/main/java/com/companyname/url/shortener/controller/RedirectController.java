package com.companyname.url.shortener.controller;

import com.companyname.url.shortener.service.UrlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.net.URI;
import java.util.Optional;

@RestController
@RequestMapping("/r")
public class RedirectController {
    
    private final UrlService urlService;
    
    public RedirectController(UrlService urlService) {
        this.urlService = urlService;
    }
    
    @GetMapping("/{code}")
    @Operation(summary = "Redirect to long URL", description = "Redirects to the original long URL")
    @ApiResponse(responseCode = "302", description = "Redirect to long URL")
    @ApiResponse(responseCode = "404", description = "Short URL not found")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        Optional<String> longUrl = urlService.getLongUrl(code);
        if (longUrl.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Short URL not found");
        }
        
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(longUrl.get()))
                .build();
    }
}