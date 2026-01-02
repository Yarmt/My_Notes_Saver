package com.zametki.api.service;

import com.zametki.api.model.Folder;
import com.zametki.api.model.Group;

import java.util.List;

/**
 * Сервис для работы с группами.
 * Инкапсулирует бизнес-логику операций с группами.
 */
public interface GroupService {

    /**
     * Создать новую группу в указанной папке.
     * Проверяет существование папки и уникальность имени группы в этой папке.
     *
     * @param folderId идентификатор папки
     * @param name название группы
     * @param description описание группы (может быть null)
     * @return созданная группа
     * @throws IllegalArgumentException если параметры некорректны
     * @throws RuntimeException если папка не найдена
     */
    Group createGroup(Long folderId, String name, String description);

    /**
     * Получить все группы указанной папки, отсортированные по дате обновления.
     *
     * @param folderId идентификатор папки
     * @return список групп
     */
    List<Group> getGroupsByFolderId(Long folderId);

    /**
     * Найти группу по ID.
     *
     * @param id идентификатор группы
     * @return группа или null если не найдена
     */
    Group getGroupById(Long id);

    /**
     * Переименовать группу.
     * Проверяет уникальность нового имени в рамках папки.
     *
     * @param groupId идентификатор группы
     * @param newName новое название
     * @return обновленная группа
     * @throws IllegalArgumentException если новое имя пустое или уже используется в папке
     * @throws RuntimeException если группа не найдена
     */
    Group renameGroup(Long groupId, String newName);

    /**
     * Обновить описание группы.
     *
     * @param groupId идентификатор группы
     * @param description новое описание
     * @return обновленная группа
     */
    Group updateGroupDescription(Long groupId, String description);

    /**
     * Удалить группу со всеми заметками.
     * Каскадное удаление выполняется автоматически через JPA.
     *
     * @param groupId идентификатор группы
     * @throws RuntimeException если группа не найдена
     */
    void deleteGroup(Long groupId);

    /**
     * Проверить существование группы с указанным именем в папке.
     *
     * @param name название группы
     * @param folderId идентификатор папки
     * @return true если группа существует
     */
    boolean existsByNameAndFolderId(String name, Long folderId);

    /**
     * Получить количество заметок в группе.
     *
     * @param groupId идентификатор группы
     * @return количество заметок
     */
    long getNoteCountByGroupId(Long groupId);

    /**
     * Найти группы без заметок.
     * Полезно для очистки пустых групп.
     *
     * @return список пустых групп
     */
    List<Group> findGroupsWithoutNotes();

    /**
     * Переместить группу в другую папку.
     * Проверяет уникальность имени в новой папке.
     *
     * @param groupId идентификатор группы
     * @param newFolderId идентификатор новой папки
     * @return обновленная группа
     * @throws IllegalArgumentException если имя группы конфликтует в новой папке
     * @throws RuntimeException если группа или папка не найдены
     */
    Group moveGroupToFolder(Long groupId, Long newFolderId);
}




