package com.companyname.url.shortener.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public class CreateUrlRequest {
    
    @NotBlank(message = "URL cannot be blank")
    @URL(message = "Invalid URL format")
    @Size(max = 2048, message = "URL too long")
    private String longUrl;
    
    public CreateUrlRequest() {}
    
    public CreateUrlRequest(String longUrl) {
        this.longUrl = longUrl;
    }
    
    public String getLongUrl() { return longUrl; }
    public void setLongUrl(String longUrl) { this.longUrl = longUrl; }
}