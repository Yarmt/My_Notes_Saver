package com.zametki.api.service;

import com.zametki.api.model.Folder;

import java.util.List;

/**
 * Сервис для работы с папками.
 * Инкапсулирует бизнес-логику операций с папками.
 */
public interface FolderService {

    /**
     * Создать новую папку.
     * Проверяет уникальность имени папки.
     *
     * @param name название папки
     * @param iconPath путь к иконке (может быть null)
     * @return созданная папка
     * @throws IllegalArgumentException если имя пустое или папка с таким именем уже существует
     */
    Folder createFolder(String name, String iconPath);

    /**
     * Получить все папки, отсортированные по дате обновления.
     *
     * @return список всех папок
     */
    List<Folder> getAllFolders();

    /**
     * Найти папку по ID.
     *
     * @param id идентификатор папки
     * @return папка или null если не найдена
     */
    Folder getFolderById(Long id);

    /**
     * Переименовать папку.
     * Проверяет уникальность нового имени.
     *
     * @param folderId идентификатор папки
     * @param newName новое название
     * @return обновленная папка
     * @throws IllegalArgumentException если новое имя пустое или уже используется
     * @throws RuntimeException если папка не найдена
     */
    Folder renameFolder(Long folderId, String newName);

    /**
     * Удалить папку со всеми группами и заметками.
     * Каскадное удаление выполняется автоматически через JPA.
     *
     * @param folderId идентификатор папки
     * @throws RuntimeException если папка не найдена
     */
    void deleteFolder(Long folderId);

    /**
     * Проверить существование папки с указанным именем.
     *
     * @param name название папки
     * @return true если папка существует
     */
    boolean existsByName(String name);

    /**
     * Получить статистику по папке.
     *
     * @param folderId идентификатор папки
     * @return массив [количество_групп, количество_заметок]
     */
    long[] getFolderStatistics(Long folderId);
}




