package com.zametki.api.repository;

import com.zametki.api.model.Folder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Репозиторий для работы с папками.
 * Предоставляет CRUD операции и кастомные запросы для папок.
 */
@Repository
public interface FolderRepository extends JpaRepository<Folder, Long> {

    /**
     * Получить все папки, отсортированные по дате обновления (новые сверху).
     * Аналог метода getAllFolders() из старого репозитория.
     */
    @Query("SELECT f FROM Folder f ORDER BY f.updatedAt DESC")
    List<Folder> findAllOrderByUpdatedAtDesc();

    /**
     * Найти папки по имени (с учетом регистра).
     * Полезно для поиска папок.
     */
    List<Folder> findByNameContainingIgnoreCase(String namePart);

    /**
     * Проверить существование папки с указанным именем.
     * Полезно для валидации при создании новых папок.
     */
    boolean existsByName(String name);

    /**
     * Получить количество групп в папке.
     * Используется для статистики и проверки перед удалением.
     */
    @Query("SELECT COUNT(g) FROM Group g WHERE g.folder.id = :folderId")
    long countGroupsByFolderId(@Param("folderId") Long folderId);

    /**
     * Получить количество заметок во всех группах папки.
     * Используется для статистики.
     */
    @Query("SELECT COUNT(n) FROM Note n WHERE n.group.folder.id = :folderId")
    long countNotesByFolderId(@Param("folderId") Long folderId);
}




