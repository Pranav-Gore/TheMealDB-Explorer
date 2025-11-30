package com.themealdbexplorer.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableWebMvc
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")  // Apply CORS to all API endpoints
                .allowedOrigins(
                    "http://localhost:3000",  // React default port
                    "http://localhost:5173"   // Vite default port
                )
                .allowedMethods("GET")        // Only allow GET requests
                .allowedHeaders("Content-Type")
                .allowCredentials(false)       // No need for credentials in this case
                .maxAge(3600);                 // Cache preflight requests for 1 hour
    }
}
