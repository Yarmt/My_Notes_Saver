package com.zametki.app.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Управление подключением к SQLite БД
 */
public class DatabaseConnection {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);
    private static final String DB_URL = "jdbc:sqlite:zametki_db.sqlite";
    private static Connection connection;

    /**
     * Получить соединение с БД
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL);
            logger.info("Подключение к БД установлено: {}", DB_URL);
            initializeDatabase();
        }
        return connection;
    }

    /**
     * Инициализировать БД (создать таблицы, если их нет)
     */
    private static void initializeDatabase() {
        try (Statement statement = connection.createStatement()) {
            // Таблица папок
            statement.execute("""
                    PRAGMA foreign_keys = ON
                    CREATE TABLE IF NOT EXISTS folders (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL,
                        icon_path TEXT,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                    """);

            // Таблица групп
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS groups (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        folder_id INTEGER NOT NULL,
                        name TEXT NOT NULL,
                        icon_path TEXT,
                        description TEXT,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (folder_id) REFERENCES folders(id) ON DELETE CASCADE
                    )
                    """);

            // Таблица заметок
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS notes (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        group_id INTEGER NOT NULL,
                        content TEXT,
                        attachments TEXT,
                        links TEXT,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        scheduled_at TIMESTAMP,
                        is_scheduled INTEGER DEFAULT 0,
                        FOREIGN KEY (group_id) REFERENCES groups(id) ON DELETE CASCADE
                    )
                    """);

            logger.info("Таблицы БД инициализированы");
        } catch (SQLException e) {
            logger.error("Ошибка при инициализации БД", e);
        }
    }

    /**
     * Закрыть соединение
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.info("Соединение с БД закрыто");
            }
        } catch (SQLException e) {
            logger.error("Ошибка при закрытии соединения", e);
        }
    }
    // check
    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            if (conn != null && !conn.isClosed()) {
                // Проверим существование таблиц
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table'")) {

                    List<String> tables = new ArrayList<>();
                    while (rs.next()) {
                        tables.add(rs.getString("name"));
                    }

                    logger.info("Таблицы в БД: {}", tables);
                    return tables.contains("folders") && tables.contains("groups") && tables.contains("notes");
                }
            }
        } catch (SQLException e) {
            logger.error("Ошибка тестирования подключения", e);
        }
        return false;
    }

}