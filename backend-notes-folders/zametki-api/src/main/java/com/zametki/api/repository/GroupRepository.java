package com.zametki.api.repository;

import com.zametki.api.model.Folder;
import com.zametki.api.model.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Репозиторий для работы с группами.
 * Предоставляет CRUD операции и кастомные запросы для групп заметок.
 */
@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {

    /**
     * Получить все группы, принадлежащие указанной папке, отсортированные по дате обновления.
     * Аналог метода getGroupsByFolderId() из старого репозитория.
     */
    @Query("SELECT g FROM Group g WHERE g.folder.id = :folderId ORDER BY g.updatedAt DESC")
    List<Group> findByFolderIdOrderByUpdatedAtDesc(@Param("folderId") Long folderId);

    /**
     * Найти группы по папке.
     * Альтернативный способ получения групп папки.
     */
    List<Group> findByFolder(Folder folder);

    /**
     * Найти группы по названию (с учетом регистра).
     * Полезно для поиска групп.
     */
    List<Group> findByNameContainingIgnoreCase(String namePart);

    /**
     * Проверить существование группы с указанным именем в конкретной папке.
     * Полезно для валидации при создании новых групп.
     */
    boolean existsByNameAndFolderId(String name, Long folderId);

    /**
     * Получить количество заметок в группе.
     * Используется для статистики и проверки перед удалением.
     */
    @Query("SELECT COUNT(n) FROM Note n WHERE n.group.id = :groupId")
    long countNotesByGroupId(@Param("groupId") Long groupId);

    /**
     * Найти группы без заметок.
     * Полезно для очистки пустых групп.
     */
    @Query("SELECT g FROM Group g WHERE g.id NOT IN (SELECT DISTINCT n.group.id FROM Note n)")
    List<Group> findGroupsWithoutNotes();

    /**
     * Получить группы с количеством заметок.
     * Возвращает массив объектов [Group, Long] для каждой группы.
     */
    @Query("SELECT g, COUNT(n) FROM Group g LEFT JOIN g.notes n GROUP BY g ORDER BY g.updatedAt DESC")
    List<Object[]> findGroupsWithNoteCount();
}




