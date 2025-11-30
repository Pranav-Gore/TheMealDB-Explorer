package com.themealdbexplorer.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
public class AppConfig {

    @Value("${cache.ttl.meals:3600000}")
    private long mealsCacheTtl;

    @Value("${cache.ttl.categories:86400000}")
    private long categoriesCacheTtl;

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        
        // Configure caches with different TTLs
        cacheManager.registerCustomCache("searchMeals",
            Caffeine.newBuilder()
                .expireAfterWrite(mealsCacheTtl, TimeUnit.MILLISECONDS)
                .maximumSize(1000)
                .recordStats()
                .build());
                
        cacheManager.registerCustomCache("randomMeal",
            Caffeine.newBuilder()
                .expireAfterWrite(mealsCacheTtl, TimeUnit.MILLISECONDS)
                .maximumSize(100)
                .recordStats()
                .build());
                
        cacheManager.registerCustomCache("categories",
            Caffeine.newBuilder()
                .expireAfterWrite(categoriesCacheTtl, TimeUnit.MILLISECONDS)
                .maximumSize(50)
                .recordStats()
                .build());
                
        cacheManager.registerCustomCache("mealsByCategory",
            Caffeine.newBuilder()
                .expireAfterWrite(mealsCacheTtl, TimeUnit.MILLISECONDS)
                .maximumSize(100)
                .recordStats()
                .build());
                
        cacheManager.registerCustomCache("mealById",
            Caffeine.newBuilder()
                .expireAfterWrite(mealsCacheTtl, TimeUnit.MILLISECONDS)
                .maximumSize(1000)
                .recordStats()
                .build());
            
        return cacheManager;
    }
}
