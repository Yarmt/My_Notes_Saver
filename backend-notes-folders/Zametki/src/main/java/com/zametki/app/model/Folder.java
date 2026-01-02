package com.zametki.app.model;

import java.time.LocalDateTime;

public class Folder {
    private Long id;
    private String name;
    private String iconPath;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Конструктор по умолчанию (обязателен!)
    public Folder() {
    }

    // Конструктор для репозитория
    public Folder(Long id, String name, String iconPath) {
        this.id = id;
        this.name = name;
        this.iconPath = iconPath;
    }

    // Конструктор с полной инициализацией
    public Folder(Long id, String name, String iconPath, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.iconPath = iconPath;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getIconPath() { return iconPath; }
    public void setIconPath(String iconPath) { this.iconPath = iconPath; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "Folder{id=" + id + ", name='" + name + "'}";
    }
}
