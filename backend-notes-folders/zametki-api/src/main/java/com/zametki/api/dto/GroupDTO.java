package com.zametki.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * DTO для группы.
 * Используется для запросов и ответов API.
 */
public class GroupDTO {

    private Long id;

    @NotNull(message = "ID папки не может быть null")
    private Long folderId;

    @NotBlank(message = "Название группы не может быть пустым")
    @Size(max = 255, message = "Название группы не может превышать 255 символов")
    private String name;

    @Size(max = 500, message = "Путь к иконке не может превышать 500 символов")
    private String iconPath;

    @Size(max = 1000, message = "Описание группы не может превышать 1000 символов")
    private String description;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Статистика (дополнительные поля для ответов)
    private Long notesCount;

    // Конструкторы
    public GroupDTO() {
    }

    public GroupDTO(Long id, Long folderId, String name, String description, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.folderId = folderId;
        this.name = name;
        this.description = description;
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

    public Long getFolderId() {
        return folderId;
    }

    public void setFolderId(Long folderId) {
        this.folderId = folderId;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public Long getNotesCount() {
        return notesCount;
    }

    public void setNotesCount(Long notesCount) {
        this.notesCount = notesCount;
    }

    @Override
    public String toString() {
        return "GroupDTO{" +
                "id=" + id +
                ", folderId=" + folderId +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", iconPath='" + iconPath + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", notesCount=" + notesCount +
                '}';
    }
}




