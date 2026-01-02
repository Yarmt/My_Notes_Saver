# Spring Data JPA Repository интерфейсы для Zametki API

## Обзор

На основе анализа старых репозиториев (FolderRepository, GroupRepository, NoteRepository) были созданы соответствующие Spring Data JPA интерфейсы с дополнительными полезными методами.

## Архитектура репозиториев

```
JpaRepository<Entity, ID>
    ├── FolderRepository
    ├── GroupRepository
    ├── NoteRepository
    └── NoteJsonRepository
```

## FolderRepository

### Основные методы:
- `findAllOrderByUpdatedAtDesc()` - все папки, отсортированные по дате обновления
- `findByNameContainingIgnoreCase(String)` - поиск по имени
- `existsByName(String)` - проверка существования папки с именем
- `countGroupsByFolderId(Long)` - количество групп в папке
- `countNotesByFolderId(Long)` - количество заметок во всех группах папки

### Использование:

```java
// Получить все папки
List<Folder> folders = folderRepository.findAllOrderByUpdatedAtDesc();

// Найти папки по имени
List<Folder> searchResults = folderRepository.findByNameContainingIgnoreCase("работа");

// Проверить существование
boolean exists = folderRepository.existsByName("Мои документы");

// Получить статистику
long groupCount = folderRepository.countGroupsByFolderId(folderId);
long noteCount = folderRepository.countNotesByFolderId(folderId);
```

## GroupRepository

### Основные методы:
- `findByFolderIdOrderByUpdatedAtDesc(Long)` - группы папки, отсортированные по дате обновления
- `findByFolder(Folder)` - группы по объекту папки
- `findByNameContainingIgnoreCase(String)` - поиск по имени
- `existsByNameAndFolderId(String, Long)` - проверка существования группы в папке
- `countNotesByGroupId(Long)` - количество заметок в группе
- `findGroupsWithoutNotes()` - группы без заметок
- `findGroupsWithNoteCount()` - группы с количеством заметок

### Использование:

```java
// Получить группы папки
List<Group> groups = groupRepository.findByFolderIdOrderByUpdatedAtDesc(folderId);

// Поиск групп
List<Group> searchResults = groupRepository.findByNameContainingIgnoreCase("важн");

// Проверить уникальность в папке
boolean exists = groupRepository.existsByNameAndFolderId("Новая группа", folderId);

// Получить статистику
long noteCount = groupRepository.countNotesByGroupId(groupId);

// Найти пустые группы
List<Group> emptyGroups = groupRepository.findGroupsWithoutNotes();

// Получить группы с количеством заметок
List<Object[]> groupsWithCount = groupRepository.findGroupsWithNoteCount();
for (Object[] result : groupsWithCount) {
    Group group = (Group) result[0];
    Long count = (Long) result[1];
    System.out.println(group.getName() + ": " + count + " заметок");
}
```

## NoteRepository

### Основные методы:

#### Поиск по группам:
- `findByGroupIdOrderByCreatedAtDesc(Long)` - заметки группы, отсортированные по дате создания
- `findByGroup(Group)` - заметки по объекту группы
- `countByGroupId(Long)` - количество заметок в группе

#### Поиск по содержимому:
- `findByContentContainingIgnoreCase(String)` - поиск по содержанию

#### Работа с расписанием:
- `findScheduledNotesForDate(LocalDateTime)` - запланированные на дату
- `findOverdueScheduledNotes(LocalDateTime)` - просроченные заметки
- `findScheduledNotesBetween(LocalDateTime, LocalDateTime)` - заметки в диапазоне дат

#### Работа с вложениями и ссылками:
- `findNotesWithAttachments()` - заметки с вложениями
- `findNotesWithLinks()` - заметки со ссылками
- `findByAttachment(String)` - заметки с конкретным вложением
- `findByLink(String)` - заметки с конкретной ссылкой

#### Специальные операции:
- `deleteByGroupId(Long)` - удалить все заметки группы
- `getNoteStatistics()` - общая статистика
- `findRecentNotes(Pageable)` - последние заметки с пагинацией

### Использование:

```java
// Получить заметки группы
List<Note> notes = noteRepository.findByGroupIdOrderByCreatedAtDesc(groupId);

// Поиск по содержанию
List<Note> searchResults = noteRepository.findByContentContainingIgnoreCase("важная информация");

// Работа с расписанием
List<Note> todayNotes = noteRepository.findScheduledNotesForDate(LocalDateTime.now());
List<Note> overdueNotes = noteRepository.findOverdueScheduledNotes(LocalDateTime.now());
List<Note> weekNotes = noteRepository.findScheduledNotesBetween(
    LocalDateTime.now(),
    LocalDateTime.now().plusDays(7)
);

// Поиск по вложениям/ссылкам
List<Note> notesWithFiles = noteRepository.findNotesWithAttachments();
List<Note> notesWithSpecificFile = noteRepository.findByAttachment("document.pdf");
List<Note> notesWithSpecificLink = noteRepository.findByLink("https://example.com");

// Статистика
Object[] stats = noteRepository.getNoteStatistics();
long totalNotes = (Long) stats[0];
long scheduledNotes = (Long) stats[1];
long notesWithAttachments = (Long) stats[2];
long notesWithLinks = (Long) stats[3];

// Последние заметки (с пагинацией)
Pageable pageable = PageRequest.of(0, 10);
List<Note> recentNotes = noteRepository.findRecentNotes(pageable);
```

## NoteJsonRepository

### Описание:
Аналогичный репозиторий для работы с `NoteJson` сущностями, которые хранят списки attachments и links в JSON формате вместо отдельных таблиц.

### Основные отличия:
- Работает с `NoteJson` вместо `Note`
- Использует JSON сериализацию для списков
- Более простая структура запросов (нет сложных запросов с коллекциями)

## Каскадные операции

### Настройка в JPA сущностях:
```java
// В Folder.java
@OneToMany(mappedBy = "folder", cascade = CascadeType.ALL, orphanRemoval = true)
private List<Group> groups = new ArrayList<>();

// В Group.java
@OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true)
private List<Note> notes = new ArrayList<>();
```

### Автоматическое поведение:
- **CascadeType.ALL** - все операции (PERSIST, MERGE, REMOVE, REFRESH, DETACH) каскадируются
- **orphanRemoval = true** - удаление "осиротевших" объектов из коллекции

### Примеры каскадных операций:

```java
// Удаление папки автоматически удалит все группы и заметки
folderRepository.deleteById(folderId);

// Удаление группы автоматически удалит все заметки
groupRepository.deleteById(groupId);

// Добавление заметки к группе
group.addNote(note);
groupRepository.save(group); // заметка сохранится автоматически
```

## Производительность

### Оптимизации запросов:
1. **Fetch стратегии**: LAZY loading для связей по умолчанию
2. **@Query с JOIN FETCH**: для загрузки связанных данных при необходимости
3. **Пагинация**: использование Pageable для больших результатов
4. **Индексы**: рекомендуется добавить в БД индексы на часто используемые поля

### Рекомендуемые индексы:
```sql
-- Для FolderRepository
CREATE INDEX idx_folders_updated_at ON folders(updated_at);

-- Для GroupRepository
CREATE INDEX idx_groups_folder_id ON groups(folder_id);
CREATE INDEX idx_groups_updated_at ON groups(updated_at);

-- Для NoteRepository
CREATE INDEX idx_notes_group_id ON notes(group_id);
CREATE INDEX idx_notes_created_at ON notes(created_at);
CREATE INDEX idx_notes_scheduled_at ON notes(scheduled_at);
CREATE INDEX idx_notes_is_scheduled ON notes(is_scheduled);
```

## Тестирование

Рекомендуется создать интеграционные тесты для репозиториев:

```java
@SpringBootTest
class RepositoryIntegrationTest {

    @Autowired
    private FolderRepository folderRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private NoteRepository noteRepository;

    @Test
    void testCascadeOperations() {
        // Создание тестовых данных
        Folder folder = new Folder("Тестовая папка");
        folder = folderRepository.save(folder);

        Group group = new Group("Тестовая группа", folder);
        group = groupRepository.save(group);

        Note note = new Note("Тестовая заметка", group);
        note = noteRepository.save(note);

        // Проверка связей
        assertEquals(1, folder.getGroups().size());
        assertEquals(1, group.getNotes().size());

        // Тест каскадного удаления
        folderRepository.delete(folder);
        assertFalse(folderRepository.existsById(folder.getId()));
        assertFalse(groupRepository.existsById(group.getId()));
        assertFalse(noteRepository.existsById(note.getId()));
    }
}
```

## Следующие шаги

1. **Создание Service слоя** - бизнес-логика, валидация, транзакции
2. **Создание DTO** - объекты для API запросов/ответов
3. **Создание Controller'ов** - REST API endpoints
4. **Настройка транзакций** - @Transactional аннотации
5. **Оптимизация запросов** - добавление индексов, кеширование
