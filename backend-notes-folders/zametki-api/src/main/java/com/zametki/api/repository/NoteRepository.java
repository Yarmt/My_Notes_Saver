package com.zametki.api.repository;

import com.zametki.api.model.Group;
import com.zametki.api.model.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Репозиторий для работы с заметками.
 * Предоставляет CRUD операции и кастомные запросы для заметок.
 */
@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {

    /**
     * Получить все заметки, принадлежащие указанной группе, отсортированные по дате создания.
     * Аналог метода getNotesByGroupId() из старого репозитория.
     */
    @Query("SELECT n FROM Note n WHERE n.group.id = :groupId ORDER BY n.createdAt DESC")
    List<Note> findByGroupIdOrderByCreatedAtDesc(@Param("groupId") Long groupId);

    /**
     * Найти заметки по группе.
     * Альтернативный способ получения заметок группы.
     */
    List<Note> findByGroup(Group group);

    /**
     * Найти заметки по содержанию (с учетом регистра).
     * Полезно для поиска заметок по тексту.
     */
    List<Note> findByContentContainingIgnoreCase(String contentPart);

    /**
     * Найти заметки, запланированные на определенную дату.
     * Полезно для напоминаний.
     */
    @Query("SELECT n FROM Note n WHERE n.isScheduled = true AND DATE(n.scheduledAt) = DATE(:date)")
    List<Note> findScheduledNotesForDate(@Param("date") LocalDateTime date);

    /**
     * Найти просроченные заметки (запланированные на прошлое время).
     * Полезно для отправки уведомлений.
     */
    @Query("SELECT n FROM Note n WHERE n.isScheduled = true AND n.scheduledAt < :now")
    List<Note> findOverdueScheduledNotes(@Param("now") LocalDateTime now);

    /**
     * Найти заметки, которые должны быть показаны в ближайшие дни.
     * Полезно для календаря напоминаний.
     */
    @Query("SELECT n FROM Note n WHERE n.isScheduled = true AND n.scheduledAt BETWEEN :start AND :end ORDER BY n.scheduledAt")
    List<Note> findScheduledNotesBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /**
     * Получить количество заметок в группе.
     * Аналог метода getNoteCountByGroupId() из старого репозитория.
     */
    long countByGroupId(Long groupId);

    /**
     * Удалить все заметки группы.
     * Аналог метода deleteNotesByGroupId() из старого репозитория.
     * Используется cascade delete в JPA, но этот метод полезен для явного удаления.
     */
    @Modifying
    @Query("DELETE FROM Note n WHERE n.group.id = :groupId")
    void deleteByGroupId(@Param("groupId") Long groupId);

    /**
     * Найти заметки с вложениями.
     * Полезно для поиска заметок с файлами.
     */
    @Query("SELECT n FROM Note n WHERE n.attachments IS NOT EMPTY")
    List<Note> findNotesWithAttachments();

    /**
     * Найти заметки со ссылками.
     * Полезно для поиска заметок с веб-ссылками.
     */
    @Query("SELECT n FROM Note n WHERE n.links IS NOT EMPTY")
    List<Note> findNotesWithLinks();

    /**
     * Найти заметки по вложениям (проверка содержимого списка).
     * Ищет заметки, у которых есть указанное вложение.
     */
    @Query("SELECT n FROM Note n WHERE :attachment MEMBER OF n.attachments")
    List<Note> findByAttachment(@Param("attachment") String attachment);

    /**
     * Найти заметки по ссылкам (проверка содержимого списка).
     * Ищет заметки, у которых есть указанная ссылка.
     */
    @Query("SELECT n FROM Note n WHERE :link MEMBER OF n.links")
    List<Note> findByLink(@Param("link") String link);

    /**
     * Получить статистику по заметкам: общее количество, запланированные, с вложениями, со ссылками.
     * Возвращает массив объектов с статистикой.
     */
    @Query("SELECT " +
           "COUNT(n), " +
           "COUNT(CASE WHEN n.isScheduled = true THEN 1 END), " +
           "COUNT(CASE WHEN n.attachments IS NOT EMPTY THEN 1 END), " +
           "COUNT(CASE WHEN n.links IS NOT EMPTY THEN 1 END) " +
           "FROM Note n")
    Object[] getNoteStatistics();

    /**
     * Найти последние созданные заметки (ограниченное количество).
     * Полезно для отображения недавней активности.
     */
    @Query("SELECT n FROM Note n ORDER BY n.createdAt DESC")
    List<Note> findRecentNotes(org.springframework.data.domain.Pageable pageable);
}




