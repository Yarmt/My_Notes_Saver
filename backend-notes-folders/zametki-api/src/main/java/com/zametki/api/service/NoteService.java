package com.zametki.api.service;

import com.zametki.api.model.Note;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Сервис для работы с заметками.
 * Инкапсулирует бизнес-логику операций с заметками.
 */
public interface NoteService {

    /**
     * Создать новую заметку в указанной группе.
     * Аналог метода onSendNote() из старого контроллера.
     * Проверяет существование группы и валидирует контент.
     *
     * @param groupId идентификатор группы
     * @param content содержание заметки
     * @param attachments список вложений (может быть null или пустым)
     * @param links список ссылок (может быть null или пустым)
     * @param scheduledAt время напоминания (может быть null)
     * @return созданная заметка
     * @throws IllegalArgumentException если параметры некорректны
     * @throws RuntimeException если группа не найдена
     */
    Note createNote(Long groupId, String content, List<String> attachments, List<String> links, LocalDateTime scheduledAt);

    /**
     * Получить все заметки указанной группы, отсортированные по дате создания.
     *
     * @param groupId идентификатор группы
     * @return список заметок
     */
    List<Note> getNotesByGroupId(Long groupId);

    /**
     * Найти заметку по ID.
     *
     * @param id идентификатор заметки
     * @return заметка или null если не найдена
     */
    Note getNoteById(Long id);

    /**
     * Обновить содержание заметки.
     *
     * @param noteId идентификатор заметки
     * @param content новое содержание
     * @return обновленная заметка
     * @throws IllegalArgumentException если содержание пустое
     * @throws RuntimeException если заметка не найдена
     */
    Note updateNoteContent(Long noteId, String content);

    /**
     * Обновить вложения заметки.
     *
     * @param noteId идентификатор заметки
     * @param attachments новый список вложений
     * @return обновленная заметка
     */
    Note updateNoteAttachments(Long noteId, List<String> attachments);

    /**
     * Обновить ссылки заметки.
     *
     * @param noteId идентификатор заметки
     * @param links новый список ссылок
     * @return обновленная заметка
     */
    Note updateNoteLinks(Long noteId, List<String> links);

    /**
     * Добавить вложение к заметке.
     *
     * @param noteId идентификатор заметки
     * @param attachment путь к вложению
     * @return обновленная заметка
     */
    Note addAttachment(Long noteId, String attachment);

    /**
     * Удалить вложение из заметки.
     *
     * @param noteId идентификатор заметки
     * @param attachment путь к вложению
     * @return обновленная заметка
     */
    Note removeAttachment(Long noteId, String attachment);

    /**
     * Добавить ссылку к заметке.
     *
     * @param noteId идентификатор заметки
     * @param link URL ссылки
     * @return обновленная заметка
     */
    Note addLink(Long noteId, String link);

    /**
     * Удалить ссылку из заметки.
     *
     * @param noteId идентификатор заметки
     * @param link URL ссылки
     * @return обновленная заметка
     */
    Note removeLink(Long noteId, String link);

    /**
     * Установить время напоминания для заметки.
     *
     * @param noteId идентификатор заметки
     * @param scheduledAt время напоминания (null для отмены)
     * @return обновленная заметка
     */
    Note scheduleNote(Long noteId, LocalDateTime scheduledAt);

    /**
     * Удалить заметку.
     *
     * @param noteId идентификатор заметки
     * @throws RuntimeException если заметка не найдена
     */
    void deleteNote(Long noteId);

    /**
     * Удалить все заметки группы.
     * Используется при удалении группы.
     *
     * @param groupId идентификатор группы
     */
    void deleteNotesByGroupId(Long groupId);

    /**
     * Найти заметки по содержанию (поиск).
     *
     * @param contentPart часть содержания для поиска
     * @return список найденных заметок
     */
    List<Note> searchNotesByContent(String contentPart);

    /**
     * Получить запланированные заметки на указанную дату.
     *
     * @param date дата для поиска
     * @return список запланированных заметок
     */
    List<Note> getScheduledNotesForDate(LocalDateTime date);

    /**
     * Получить просроченные заметки.
     *
     * @return список просроченных заметок
     */
    List<Note> getOverdueScheduledNotes();

    /**
     * Получить статистику по заметкам.
     *
     * @return массив [всего_заметок, запланированных, с_вложениями, со_ссылками]
     */
    long[] getNoteStatistics();
}




