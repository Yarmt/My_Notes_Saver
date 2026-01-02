package com.zametki.api.service;

import com.zametki.api.model.Folder;
import com.zametki.api.model.Group;
import com.zametki.api.model.Note;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({FolderServiceImpl.class, GroupServiceImpl.class, NoteServiceImpl.class})
@ActiveProfiles("test")
class ServiceIntegrationTest {

    @Autowired
    private FolderService folderService;

    @Autowired
    private GroupService groupService;

    @Autowired
    private NoteService noteService;

    @Test
    void testFullWorkflow() {
        // Создание папки
        Folder folder = folderService.createFolder("Тестовая папка", "/icons/folder.png");
        assertNotNull(folder.getId());
        assertEquals("Тестовая папка", folder.getName());

        // Создание группы
        Group group = groupService.createGroup(folder.getId(), "Тестовая группа", "Описание группы");
        assertNotNull(group.getId());
        assertEquals("Тестовая группа", group.getName());
        assertEquals(folder.getId(), group.getFolder().getId());

        // Создание заметки (аналог onSendNote)
        Note note = noteService.createNote(
            group.getId(),
            "Тестовое содержание заметки",
            Arrays.asList("file1.pdf", "file2.docx"),
            Arrays.asList("https://example.com", "https://google.com"),
            LocalDateTime.now().plusDays(1)
        );
        assertNotNull(note.getId());
        assertEquals("Тестовое содержание заметки", note.getContent());
        assertEquals(2, note.getAttachments().size());
        assertEquals(2, note.getLinks().size());
        assertTrue(note.getIsScheduled());

        // Проверка получения данных
        List<Folder> folders = folderService.getAllFolders();
        assertFalse(folders.isEmpty());

        List<Group> groups = groupService.getGroupsByFolderId(folder.getId());
        assertEquals(1, groups.size());

        List<Note> notes = noteService.getNotesByGroupId(group.getId());
        assertEquals(1, notes.size());

        // Тест переименования
        Folder renamedFolder = folderService.renameFolder(folder.getId(), "Переименованная папка");
        assertEquals("Переименованная папка", renamedFolder.getName());

        Group renamedGroup = groupService.renameGroup(group.getId(), "Переименованная группа");
        assertEquals("Переименованная группа", renamedGroup.getName());

        // Тест поиска
        List<Note> searchResults = noteService.searchNotesByContent("тестовое");
        assertFalse(searchResults.isEmpty());

        // Тест статистики
        long[] folderStats = folderService.getFolderStatistics(folder.getId());
        assertEquals(1, folderStats[0]); // 1 группа
        assertEquals(1, folderStats[1]); // 1 заметка

        long noteCount = groupService.getNoteCountByGroupId(group.getId());
        assertEquals(1, noteCount);

        long[] noteStats = noteService.getNoteStatistics();
        assertEquals(1, noteStats[0]); // всего заметок
        assertEquals(1, noteStats[1]); // запланированных
        assertEquals(1, noteStats[2]); // с вложениями
        assertEquals(1, noteStats[3]); // со ссылками

        // Тест обновления заметки
        Note updatedNote = noteService.addAttachment(note.getId(), "file3.jpg");
        assertEquals(3, updatedNote.getAttachments().size());

        updatedNote = noteService.removeAttachment(note.getId(), "file1.pdf");
        assertEquals(2, updatedNote.getAttachments().size());
        assertFalse(updatedNote.getAttachments().contains("file1.pdf"));

        // Тест каскадного удаления группы
        groupService.deleteGroup(group.getId());

        // Проверка что заметка тоже удалена
        assertNull(noteService.getNoteById(note.getId()));

        // Проверка что группа удалена
        assertNull(groupService.getGroupById(group.getId()));

        // Папка остается
        assertNotNull(folderService.getFolderById(folder.getId()));
    }

    @Test
    void testValidation() {
        // Тест валидации пустого имени папки
        assertThrows(IllegalArgumentException.class, () -> {
            folderService.createFolder("", null);
        });

        // Тест валидации пустого содержания заметки
        assertThrows(IllegalArgumentException.class, () -> {
            noteService.createNote(1L, "", null, null, null);
        });

        // Тест валидации несуществующей группы при создании заметки
        assertThrows(RuntimeException.class, () -> {
            noteService.createNote(999L, "Контент", null, null, null);
        });
    }

    @Test
    void testUniqueness() {
        // Создание первой папки
        Folder folder1 = folderService.createFolder("Уникальная папка", null);
        assertNotNull(folder1);

        // Попытка создать папку с тем же именем
        assertThrows(IllegalArgumentException.class, () -> {
            folderService.createFolder("Уникальная папка", null);
        });

        // Создание групп в одной папке
        Group group1 = groupService.createGroup(folder1.getId(), "Группа 1", null);
        assertNotNull(group1);

        // Попытка создать группу с тем же именем в той же папке
        assertThrows(IllegalArgumentException.class, () -> {
            groupService.createGroup(folder1.getId(), "Группа 1", null);
        });
    }
}




