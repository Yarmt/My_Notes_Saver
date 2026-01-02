package com.zametki.app.repository;

import com.zametki.app.database.DatabaseConnection;
import com.zametki.app.model.Group;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Репозиторий для работы с группами
 */
public class GroupRepository {
    private static final Logger logger = LoggerFactory.getLogger(GroupRepository.class);

    /**
     * Создать новую группу
     */
    public Group createGroup(long folderId, String name, String description) {
        String sql = "INSERT INTO groups (folder_id, name, description) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setLong(1, folderId);
            pstmt.setString(2, name);
            pstmt.setString(3, description);
            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    long id = generatedKeys.getLong(1);
                    return new Group(id, folderId, name, description);
                }
            }
        } catch (SQLException e) {
            logger.error("Ошибка при создании группы", e);
        }
        return null;
    }


    /**
     * Получить группы по папке
     */
    public static List<Group> getGroupsByFolderId(long folderId) {
        List<Group> groups = new ArrayList<>();
        String sql = "SELECT id, folder_id, name, icon_path, description FROM groups WHERE folder_id = ? ORDER BY updated_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, folderId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Group group = new Group(
                            rs.getLong("id"),
                            rs.getLong("folder_id"),
                            rs.getString("name"),
                            rs.getString("icon_path")
                    );
                    group.setDescription(rs.getString("description"));
                    groups.add(group);
                }
            }
            logger.info("Получено групп для папки {}: {}", folderId, groups.size());
        } catch (SQLException e) {
            logger.error("Ошибка при получении групп", e);
        }
        return groups;
    }

    /**
     * Получить группу по ID
     */
    public static Group getGroupById(long id) {
        String sql = "SELECT id, folder_id, name, icon_path, description FROM groups WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Group group = new Group(
                            rs.getLong("id"),
                            rs.getLong("folder_id"),
                            rs.getString("name"),
                            rs.getString("icon_path")
                    );
                    group.setDescription(rs.getString("description"));
                    return group;
                }
            }
        } catch (SQLException e) {
            logger.error("Ошибка при получении группы по ID: {}", id, e);
        }
        return null;
    }

    /**
     * Обновить группу
     */
    public static void updateGroup(Group group) {
        String sql = "UPDATE groups SET name = ?, description = ?, icon_path = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, group.getName());
            pstmt.setString(2, group.getDescription());
            pstmt.setString(3, group.getIconPath());
            pstmt.setLong(4, group.getId());
            pstmt.executeUpdate();
            logger.info("Группа обновлена: {} (ID: {})", group.getName(), group.getId());
        } catch (SQLException e) {
            logger.error("Ошибка при обновлении группы", e);
        }
    }

    /**
     * Удалить группу
     */
    public static void deleteGroup(long id) {
        String sql = "DELETE FROM groups WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            pstmt.executeUpdate();
            logger.info("Группа удалена: ID {}", id);
        } catch (SQLException e) {
            logger.error("Ошибка при удалении группы", e);
        }
    }
}
