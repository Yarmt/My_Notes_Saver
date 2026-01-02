package com.zametki.app.repository;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.zametki.app.database.DatabaseConnection;
import com.zametki.app.model.Note;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Репозиторий для работы с заметками
 */
public class NoteRepository {
    private static final Logger logger = LoggerFactory.getLogger(NoteRepository.class);
    private static final Gson gson = new Gson();
    private static final Type STRING_LIST_TYPE = new TypeToken<List<String>>(){}.getType();

    /**
     * Создать новую заметку
     */
    public Note createNote(Note note) {
        String sql = "INSERT INTO notes (group_id, content, attachments, links, created_at) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setLong(1, note.getGroupId());
            pstmt.setString(2, note.getContent());

            // Сериализация списков в JSON
            String attachmentsJson = note.getAttachments() != null ? gson.toJson(note.getAttachments()) : "[]";
            String linksJson = note.getLinks() != null ? gson.toJson(note.getLinks()) : "[]";

            pstmt.setString(3, attachmentsJson);
            pstmt.setString(4, linksJson);

            // Установка текущего времени
            pstmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        long id = generatedKeys.getLong(1);
                        note.setId(id);
                        logger.info("Заметка создана (ID: {}) для группы: {}", id, note.getGroupId());
                        return note;
                    }
                }
            }

        } catch (SQLException e) {
            logger.error("Ошибка при создании заметки для группы {}: {}", note.getGroupId(), e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Получить заметки по ID группы
     */
    public List<Note> getNotesByGroupId(long groupId) {
        List<Note> notes = new ArrayList<>();
        String sql = "SELECT id, group_id, content, attachments, links, created_at, updated_at " +
                "FROM notes WHERE group_id = ? ORDER BY created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, groupId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Note note = mapResultSetToNote(rs);
                    notes.add(note);
                }
            }
            logger.info("Получено {} заметок для группы ID: {}", notes.size(), groupId);

        } catch (SQLException e) {
            logger.error("Ошибка при получении заметок для группы {}: {}", groupId, e.getMessage());
            e.printStackTrace();
        }
        return notes;
    }

    /**
     * Получить заметку по ID
     */
    public Note getNoteById(long id) {
        String sql = "SELECT id, group_id, content, attachments, links, created_at, updated_at " +
                "FROM notes WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToNote(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Ошибка при получении заметки по ID {}: {}", id, e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Обновить заметку
     */
    public boolean updateNote(Note note) {
        String sql = "UPDATE notes SET content = ?, attachments = ?, links = ?, updated_at = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, note.getContent());

            // Сериализация списков в JSON
            String attachmentsJson = note.getAttachments() != null ? gson.toJson(note.getAttachments()) : "[]";
            String linksJson = note.getLinks() != null ? gson.toJson(note.getLinks()) : "[]";

            pstmt.setString(2, attachmentsJson);
            pstmt.setString(3, linksJson);
            pstmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setLong(5, note.getId());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                logger.info("Заметка обновлена (ID: {})", note.getId());
                return true;
            }

        } catch (SQLException e) {
            logger.error("Ошибка при обновлении заметки ID {}: {}", note.getId(), e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Удалить заметку
     */
    public boolean deleteNote(long id) {
        String sql = "DELETE FROM notes WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                logger.info("Заметка удалена: ID {}", id);
                return true;
            }

        } catch (SQLException e) {
            logger.error("Ошибка при удалении заметки ID {}: {}", id, e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Удалить все заметки группы
     */
    public boolean deleteNotesByGroupId(long groupId) {
        String sql = "DELETE FROM notes WHERE group_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, groupId);

            int affectedRows = pstmt.executeUpdate();
            logger.info("Удалено {} заметок группы ID: {}", affectedRows, groupId);
            return affectedRows > 0;

        } catch (SQLException e) {
            logger.error("Ошибка при удалении заметок группы {}: {}", groupId, e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Вспомогательный метод для маппинга ResultSet в объект Note
     */
    private Note mapResultSetToNote(ResultSet rs) throws SQLException {
        Note note = new Note();
        note.setId(rs.getLong("id"));
        note.setGroupId(rs.getLong("group_id"));
        note.setContent(rs.getString("content"));

        // Десериализация JSON в списки
        String attachmentsJson = rs.getString("attachments");
        if (attachmentsJson != null && !attachmentsJson.isEmpty()) {
            try {
                List<String> attachments = gson.fromJson(attachmentsJson, STRING_LIST_TYPE);
                note.setAttachments(attachments != null ? attachments : new ArrayList<>());
            } catch (Exception e) {
                logger.warn("Ошибка десериализации attachments: {}", e.getMessage());
                note.setAttachments(new ArrayList<>());
            }
        } else {
            note.setAttachments(new ArrayList<>());
        }

        String linksJson = rs.getString("links");
        if (linksJson != null && !linksJson.isEmpty()) {
            try {
                List<String> links = gson.fromJson(linksJson, STRING_LIST_TYPE);
                note.setLinks(links != null ? links : new ArrayList<>());
            } catch (Exception e) {
                logger.warn("Ошибка десериализации links: {}", e.getMessage());
                note.setLinks(new ArrayList<>());
            }
        } else {
            note.setLinks(new ArrayList<>());
        }

        // Обработка временных меток
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            note.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            note.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return note;
    }

    /**
     * Получить количество заметок в группе
     */
    public int getNoteCountByGroupId(long groupId) {
        String sql = "SELECT COUNT(*) FROM notes WHERE group_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, groupId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            logger.error("Ошибка при подсчете заметок группы {}: {}", groupId, e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }
}
