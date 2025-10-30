package com.companyname.url.shortener.repository;

import com.companyname.url.shortener.entity.UrlMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UrlMappingRepository extends JpaRepository<UrlMapping, Long> {
    
    Optional<UrlMapping> findByCode(String code);
    
    Optional<UrlMapping> findByLongUrl(String longUrl);
    
    @Modifying
    @Query("UPDATE UrlMapping u SET u.hitCount = u.hitCount + 1 WHERE u.code = :code")
    void incrementHitCount(String code);
}