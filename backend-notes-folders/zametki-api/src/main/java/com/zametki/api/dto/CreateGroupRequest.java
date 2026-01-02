package com.zametki.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO для запроса на создание группы.
 */
public class CreateGroupRequest {

    @NotNull(message = "ID папки не может быть null")
    private Long folderId;

    @NotBlank(message = "Название группы не может быть пустым")
    @Size(max = 255, message = "Название группы не может превышать 255 символов")
    private String name;

    @Size(max = 1000, message = "Описание группы не может превышать 1000 символов")
    private String description;

    @Size(max = 500, message = "Путь к иконке не может превышать 500 символов")
    private String iconPath;

    // Конструкторы
    public CreateGroupRequest() {
    }

    public CreateGroupRequest(Long folderId, String name) {
        this.folderId = folderId;
        this.name = name;
    }

    public CreateGroupRequest(Long folderId, String name, String description) {
        this.folderId = folderId;
        this.name = name;
        this.description = description;
    }

    // Геттеры и сеттеры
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIconPath() {
        return iconPath;
    }

    public void setIconPath(String iconPath) {
        this.iconPath = iconPath;
    }

    @Override
    public String toString() {
        return "CreateGroupRequest{" +
                "folderId=" + folderId +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", iconPath='" + iconPath + '\'' +
                '}';
    }
}




