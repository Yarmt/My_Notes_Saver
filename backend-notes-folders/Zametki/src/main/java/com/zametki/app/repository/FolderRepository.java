package com.zametki.app.repository;

import com.zametki.app.database.DatabaseConnection;
import com.zametki.app.model.Folder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Репозиторий для работы с папками
 */
public class FolderRepository {
    private static final Logger logger = LoggerFactory.getLogger(FolderRepository.class);

    /**
     * Создать новую папку
     */
    public Folder createFolder(String name, String iconPath) {
        String sql = "INSERT INTO folders (name, icon_path) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, name);
            pstmt.setString(2, iconPath);
            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    long id = generatedKeys.getLong(1);
                    logger.info("Папка создана: {} (ID: {})", name, id);
                    return new Folder(id, name, iconPath);
                }
            }
        } catch (SQLException e) {
            logger.error("Ошибка при создании папки", e);
        }
        return null;
    }

    /**
     * Получить все папки
     */
    public List<Folder> getAllFolders() {
        List<Folder> folders = new ArrayList<>();
        String sql = "SELECT id, name, icon_path, created_at, updated_at FROM folders ORDER BY updated_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Folder folder = new Folder();
                folder.setId(rs.getLong("id"));
                folder.setName(rs.getString("name"));
                folder.setIconPath(rs.getString("icon_path"));

                // Важно: заполняем временные метки
                Timestamp createdAt = rs.getTimestamp("created_at");
                Timestamp updatedAt = rs.getTimestamp("updated_at");

                if (createdAt != null) {
                    folder.setCreatedAt(createdAt.toLocalDateTime());
                }
                if (updatedAt != null) {
                    folder.setUpdatedAt(updatedAt.toLocalDateTime());
                }

                folders.add(folder);
            }
            logger.info("Получено папок: {}", folders.size());
        } catch (SQLException e) {
            logger.error("Ошибка при получении папок", e);
        }
        return folders;
    }


    /**
     * Получить папку по ID
     */
    public static Folder getFolderById(long id) {
        String sql = "SELECT id, name, icon_path, created_at, updated_at FROM folders WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Folder(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("icon_path")
                    );
                }
            }
        } catch (SQLException e) {
            logger.error("Ошибка при получении папки по ID: {}", id, e);
        }
        return null;
    }

    /**
     * Обновить папку
     */
    public static void updateFolder(Folder folder) {
        String sql = "UPDATE folders SET name = ?, icon_path = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, folder.getName());
            pstmt.setString(2, folder.getIconPath());
            pstmt.setLong(3, folder.getId());
            pstmt.executeUpdate();
            logger.info("Папка обновлена: {} (ID: {})", folder.getName(), folder.getId());
        } catch (SQLException e) {
            logger.error("Ошибка при обновлении папки", e);
        }
    }

    /**
     * Удалить папку
     */
    public static void deleteFolder(long id) {
        String sql = "DELETE FROM folders WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            pstmt.executeUpdate();
            logger.info("Папка удалена: ID {}", id);
        } catch (SQLException e) {
            logger.error("Ошибка при удалении папки", e);
        }
    }
}