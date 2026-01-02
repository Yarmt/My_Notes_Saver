package com.zametki.api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST контроллер для управления пользователями.
 * Предоставляет эндпоинты для получения информации о текущем пользователе.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class UserController {

    /**
     * Получить профиль текущего пользователя.
     * Простая версия для тестирования.
     */
    @GetMapping("/user/profile")
    public ResponseEntity<String> getCurrentUser(
            @RequestHeader(value = "X-User-ID", required = false) String userId,
            @RequestParam(value = "userId", required = false) String userIdParam) {

        String userIdValue = userId != null ? userId : (userIdParam != null ? userIdParam : "test-user");

        String json = "{\"success\":true,\"message\":\"Профиль пользователя получен\",\"data\":{\"id\":\"" + userIdValue + "\",\"email\":\"user@example.com\",\"fullName\":\"Пользователь\",\"createdAt\":\"2025-12-26\"},\"timestamp\":\"" + java.time.LocalDateTime.now().toString() + "\"}";

        return ResponseEntity.ok(json);
    }

    /**
     * Альтернативный эндпоинт для совместимости с фронтендом
     */
    @GetMapping("/users/me")
    public ResponseEntity<String> getCurrentUserAlt(
            @RequestHeader(value = "X-User-ID", required = false) String userId,
            @RequestParam(value = "userId", required = false) String userIdParam) {

        return getCurrentUser(userId, userIdParam);
    }
}
