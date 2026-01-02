package com.zametki.api.controller;

import org.springframework.web.bind.annotation.*;

/**
 * REST контроллер для управления профилем пользователя.
 * Предоставляет эндпоинты для получения информации о текущем пользователе.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class ProfileController {

    /**
     * Получить профиль текущего пользователя.
     * Простая версия для тестирования.
     */
    @GetMapping("/user/profile")
    public String getCurrentUser() {
        return "{\"success\":true,\"message\":\"Профиль пользователя получен\",\"data\":{\"id\":\"test-user\",\"email\":\"user@example.com\",\"fullName\":\"Пользователь\",\"createdAt\":\"2025-12-26\"},\"timestamp\":\"2025-12-26T16:00:00\"}";
    }

    /**
     * Альтернативный эндпоинт для совместимости с фронтендом
     */
    @GetMapping("/users/me")
    public String getCurrentUserAlt() {
        return getCurrentUser();
    }
}
