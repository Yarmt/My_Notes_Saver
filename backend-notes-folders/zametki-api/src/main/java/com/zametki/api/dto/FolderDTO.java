package com.zametki.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * DTO для папки.
 * Используется для запросов и ответов API.
 */
public class FolderDTO {

    private Long id;

    @NotBlank(message = "Название папки не может быть пустым")
    @Size(max = 255, message = "Название папки не может превышать 255 символов")
    private String name;

    @Size(max = 500, message = "Путь к иконке не может превышать 500 символов")
    private String iconPath;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Статистика (дополнительные поля для ответов)
    private Long groupsCount;
    private Long notesCount;

    // Конструкторы
    public FolderDTO() {
    }

    public FolderDTO(Long id, String name, String iconPath, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.iconPath = iconPath;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Геттеры и сеттеры
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIconPath() {
        return iconPath;
    }

    public void setIconPath(String iconPath) {
        this.iconPath = iconPath;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getGroupsCount() {
        return groupsCount;
    }

    public void setGroupsCount(Long groupsCount) {
        this.groupsCount = groupsCount;
    }

    public Long getNotesCount() {
        return notesCount;
    }

    public void setNotesCount(Long notesCount) {
        this.notesCount = notesCount;
    }

    @Override
    public String toString() {
        return "FolderDTO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", iconPath='" + iconPath + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", groupsCount=" + groupsCount +
                ", notesCount=" + notesCount +
                '}';
    }
}




