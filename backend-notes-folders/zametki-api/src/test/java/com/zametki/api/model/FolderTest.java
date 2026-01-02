package com.zametki.api.model;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class FolderTest {

    @Test
    void testFolderCreation() {
        // Создание папки
        Folder folder = new Folder();
        folder.setName("Тестовая папка");
        folder.setIconPath("/icons/folder.png");

        assertNotNull(folder);
        assertEquals("Тестовая папка", folder.getName());
        assertEquals("/icons/folder.png", folder.getIconPath());
        assertNotNull(folder.getGroups());
        assertTrue(folder.getGroups().isEmpty());
    }

    @Test
    void testFolderWithGroups() {
        // Создание папки с группами
        Folder folder = new Folder("Основная папка");
        folder.setIconPath("/icons/main.png");

        Group group1 = new Group("Группа 1", folder);
        Group group2 = new Group("Группа 2", folder);

        folder.addGroup(group1);
        folder.addGroup(group2);

        assertEquals(2, folder.getGroups().size());
        assertEquals(folder, group1.getFolder());
        assertEquals(folder, group2.getFolder());
    }

    @Test
    void testFolderEqualsAndHashCode() {
        Folder folder1 = new Folder("Папка");
        folder1.setId(1L);

        Folder folder2 = new Folder("Другая папка");
        folder2.setId(1L);

        Folder folder3 = new Folder("Третья папка");
        folder3.setId(2L);

        assertEquals(folder1, folder2);
        assertNotEquals(folder1, folder3);
        assertEquals(folder1.hashCode(), folder2.hashCode());
    }

    @Test
    void testFolderToString() {
        Folder folder = new Folder("Тест");
        folder.setId(1L);
        folder.setIconPath("/test.png");

        String toString = folder.toString();
        assertTrue(toString.contains("id=1"));
        assertTrue(toString.contains("name='Тест'"));
        assertTrue(toString.contains("iconPath='/test.png'"));
    }
}




