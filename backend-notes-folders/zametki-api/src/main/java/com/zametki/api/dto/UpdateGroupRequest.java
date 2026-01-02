package com.zametki.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO для запроса на обновление группы.
 */
public class UpdateGroupRequest {

    @NotBlank(message = "Название группы не может быть пустым")
    @Size(max = 255, message = "Название группы не может превышать 255 символов")
    private String name;

    @Size(max = 1000, message = "Описание группы не может превышать 1000 символов")
    private String description;

    @Size(max = 500, message = "Путь к иконке не может превышать 500 символов")
    private String iconPath;

    // Конструкторы
    public UpdateGroupRequest() {
    }

    public UpdateGroupRequest(String name) {
        this.name = name;
    }

    public UpdateGroupRequest(String name, String description) {
        this.name = name;
        this.description = description;
    }

    // Геттеры и сеттеры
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
        return "UpdateGroupRequest{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", iconPath='" + iconPath + '\'' +
                '}';
    }
}




