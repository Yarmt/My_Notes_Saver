package com.zametki.api.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Конфигурация веб-слоя приложения.
 * Настраивает CORS для фронтенда.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns(
                        "http://localhost:5173",  // Vite (React)
                        "http://localhost:3000",  // Create React App
                        "http://localhost:8081",  // Дополнительный порт
                        "http://127.0.0.1:5173",  // Альтернативный localhost
                        "http://127.0.0.1:3000"   // Альтернативный localhost
                )
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600); // Кеширование preflight запросов на 1 час
    }
}




