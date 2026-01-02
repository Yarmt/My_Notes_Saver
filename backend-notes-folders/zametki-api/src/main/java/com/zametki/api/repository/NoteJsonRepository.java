package com.zametki.api.repository;

import com.zametki.api.model.Group;
import com.zametki.api.model.NoteJson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Репозиторий для работы с заметками в JSON формате.
 * Альтернативная версия NoteRepository для работы с NoteJson сущностями.
 */
@Repository
public interface NoteJsonRepository extends JpaRepository<NoteJson, Long> {

    /**
     * Получить все заметки группы, отсортированные по дате создания.
     */
    @Query("SELECT n FROM NoteJson n WHERE n.group.id = :groupId ORDER BY n.createdAt DESC")
    List<NoteJson> findByGroupIdOrderByCreatedAtDesc(@Param("groupId") Long groupId);

    /**
     * Найти заметки по группе.
     */
    List<NoteJson> findByGroup(Group group);

    /**
     * Найти заметки по содержанию.
     */
    List<NoteJson> findByContentContainingIgnoreCase(String contentPart);

    /**
     * Найти запланированные заметки на определенную дату.
     */
    @Query("SELECT n FROM NoteJson n WHERE n.isScheduled = true AND DATE(n.scheduledAt) = DATE(:date)")
    List<NoteJson> findScheduledNotesForDate(@Param("date") LocalDateTime date);

    /**
     * Найти просроченные заметки.
     */
    @Query("SELECT n FROM NoteJson n WHERE n.isScheduled = true AND n.scheduledAt < :now")
    List<NoteJson> findOverdueScheduledNotes(@Param("now") LocalDateTime now);

    /**
     * Получить количество заметок в группе.
     */
    long countByGroupId(Long groupId);
}




