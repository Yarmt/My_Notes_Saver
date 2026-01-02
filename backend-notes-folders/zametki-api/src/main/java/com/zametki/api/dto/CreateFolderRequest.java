package com.zametki.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO для запроса на создание папки.
 */
public class CreateFolderRequest {

    @NotBlank(message = "Название папки не может быть пустым")
    @Size(max = 255, message = "Название папки не может превышать 255 символов")
    private String name;

    @Size(max = 500, message = "Путь к иконке не может превышать 500 символов")
    private String iconPath;

    // Конструкторы
    public CreateFolderRequest() {
    }

    public CreateFolderRequest(String name) {
        this.name = name;
    }

    public CreateFolderRequest(String name, String iconPath) {
        this.name = name;
        this.iconPath = iconPath;
    }

    // Геттеры и сеттеры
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

    @Override
    public String toString() {
        return "CreateFolderRequest{" +
                "name='" + name + '\'' +
                ", iconPath='" + iconPath + '\'' +
                '}';
    }
}




