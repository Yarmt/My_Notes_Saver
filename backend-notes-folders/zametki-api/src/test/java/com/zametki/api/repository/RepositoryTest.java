package com.zametki.api.repository;

import com.zametki.api.model.Folder;
import com.zametki.api.model.Group;
import com.zametki.api.model.Note;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class RepositoryTest {

    @Autowired
    private FolderRepository folderRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private NoteRepository noteRepository;

    @Test
    void testFolderRepository() {
        // Создание папки
        Folder folder = new Folder("Тестовая папка");
        folder = folderRepository.save(folder);

        assertNotNull(folder.getId());

        // Поиск папки
        List<Folder> folders = folderRepository.findAllOrderByUpdatedAtDesc();
        assertFalse(folders.isEmpty());

        // Проверка существования
        boolean exists = folderRepository.existsByName("Тестовая папка");
        assertTrue(exists);

        // Поиск по имени
        List<Folder> searchResults = folderRepository.findByNameContainingIgnoreCase("тест");
        assertFalse(searchResults.isEmpty());
    }

    @Test
    void testGroupRepository() {
        // Создание папки
        Folder folder = new Folder("Папка для групп");
        folder = folderRepository.save(folder);

        // Создание группы
        Group group = new Group("Тестовая группа", folder);
        group = groupRepository.save(group);

        assertNotNull(group.getId());

        // Поиск групп папки
        List<Group> groups = groupRepository.findByFolderIdOrderByUpdatedAtDesc(folder.getId());
        assertEquals(1, groups.size());
        assertEquals("Тестовая группа", groups.get(0).getName());

        // Проверка существования
        boolean exists = groupRepository.existsByNameAndFolderId("Тестовая группа", folder.getId());
        assertTrue(exists);
    }

    @Test
    void testNoteRepository() {
        // Создание папки и группы
        Folder folder = new Folder("Папка для заметок");
        folder = folderRepository.save(folder);

        Group group = new Group("Группа для заметок", folder);
        group = groupRepository.save(group);

        // Создание заметки
        Note note = new Note("Тестовая заметка", group);
        note.addAttachment("test.pdf");
        note.addLink("https://example.com");
        note = noteRepository.save(note);

        assertNotNull(note.getId());

        // Поиск заметок группы
        List<Note> notes = noteRepository.findByGroupIdOrderByCreatedAtDesc(group.getId());
        assertEquals(1, notes.size());
        assertEquals("Тестовая заметка", notes.get(0).getContent());

        // Проверка количества
        long count = noteRepository.countByGroupId(group.getId());
        assertEquals(1, count);

        // Поиск по содержанию
        List<Note> searchResults = noteRepository.findByContentContainingIgnoreCase("тестовая");
        assertFalse(searchResults.isEmpty());

        // Поиск по вложениям
        List<Note> notesWithAttachments = noteRepository.findNotesWithAttachments();
        assertFalse(notesWithAttachments.isEmpty());

        List<Note> notesWithSpecificFile = noteRepository.findByAttachment("test.pdf");
        assertFalse(notesWithSpecificFile.isEmpty());
    }

    @Test
    void testCascadeDelete() {
        // Создание иерархии
        Folder folder = new Folder("Каскадная папка");
        folder = folderRepository.save(folder);

        Group group = new Group("Каскадная группа", folder);
        group = groupRepository.save(group);

        Note note = new Note("Каскадная заметка", group);
        note = noteRepository.save(note);

        // Проверка что все создано
        assertTrue(folderRepository.existsById(folder.getId()));
        assertTrue(groupRepository.existsById(group.getId()));
        assertTrue(noteRepository.existsById(note.getId()));

        // Каскадное удаление папки
        folderRepository.delete(folder);

        // Проверка что все удалено
        assertFalse(folderRepository.existsById(folder.getId()));
        assertFalse(groupRepository.existsById(group.getId()));
        assertFalse(noteRepository.existsById(note.getId()));
    }
}




