package com.zametki.api.dto;

/**
 * DTO для профиля пользователя.
 * Используется для возврата информации о текущем пользователе.
 */
public class UserProfileDTO {
    private String id;
    private String email;
    private String fullName;
    private String avatarUrl;
    private String createdAt;

    public UserProfileDTO() {}

    public UserProfileDTO(String id, String email, String fullName, String avatarUrl, String createdAt) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.avatarUrl = avatarUrl;
        this.createdAt = createdAt;
    }

    // Getters and setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
