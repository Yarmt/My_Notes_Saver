package com.zametki.api;

import com.zametki.api.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class HelloController {

    @GetMapping("/")
    public ResponseEntity<ApiResponse<Map<String, Object>>> home() {
        Map<String, Object> apiInfo = new HashMap<>();
        apiInfo.put("name", "Zametki API");
        apiInfo.put("version", "1.0.0");
        apiInfo.put("description", "REST API для управления заметками, группами и папками");
        apiInfo.put("documentation", "/api/hello");

        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("notes", "/api/groups/{groupId}/notes");
        endpoints.put("groups", "/api/folders/{folderId}/groups");
        endpoints.put("folders", "/api/folders");
        endpoints.put("statistics", "/api/statistics");
        apiInfo.put("endpoints", endpoints);

        return ResponseEntity.ok(
            ApiResponse.success("Zametki API готов к работе", apiInfo)
        );
    }

    @GetMapping("/api/hello")
    public ResponseEntity<ApiResponse<String>> hello() {
        return ResponseEntity.ok(
            ApiResponse.success("Hello from Zametki API!", "Hello from Zametki API!")
        );
    }

    @GetMapping("/api/user/profile")
    public ResponseEntity<ApiResponse<Map<String, String>>> getUserProfile() {
        Map<String, String> profile = new HashMap<>();
        profile.put("id", "test-user");
        profile.put("email", "user@example.com");
        profile.put("fullName", "Пользователь");
        profile.put("createdAt", "2025-12-26");

        return ResponseEntity.ok(
            ApiResponse.success("Профиль пользователя получен", profile)
        );
    }

    @GetMapping("/api/users/me")
    public ResponseEntity<ApiResponse<Map<String, String>>> getCurrentUser() {
        return getUserProfile();
    }
}


