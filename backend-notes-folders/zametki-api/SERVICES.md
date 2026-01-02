# Сервисный слой Zametki API

## Обзор

Сервисный слой инкапсулирует всю бизнес-логику приложения и предоставляет высокоуровневый API для работы с сущностями. Сервисы анализируют логику старого MainController.java и реализуют соответствующие операции с полной валидацией, транзакционностью и логированием.

## Архитектура сервисов

```
Controller Layer
    ↓ (HTTP requests)
Service Layer (Business Logic)
├── FolderService     - бизнес-логика папок
├── GroupService      - бизнес-логика групп
└── NoteService       - бизнес-логика заметок
    ↓ (Data access)
Repository Layer
```

## FolderService

### Основные методы:

#### Создание и получение:
- `createFolder(String name, String iconPath)` - создание папки с валидацией
- `getAllFolders()` - получение всех папок
- `getFolderById(Long id)` - получение папки по ID

#### Изменение и удаление:
- `renameFolder(Long folderId, String newName)` - переименование с проверкой уникальности
- `deleteFolder(Long folderId)` - удаление папки со всеми группами и заметками

#### Служебные методы:
- `existsByName(String name)` - проверка существования папки
- `getFolderStatistics(Long folderId)` - статистика папки [группы, заметки]

### Бизнес-правила:
- Название папки обязательно и не может быть пустым
- Название должно быть уникальным среди всех папок
- Каскадное удаление: папка → группы → заметки
- Все операции логируются

## GroupService

### Основные методы:

#### Создание и получение:
- `createGroup(Long folderId, String name, String description)` - создание группы в папке
- `getGroupsByFolderId(Long folderId)` - группы папки, отсортированные по дате обновления
- `getGroupById(Long id)` - получение группы по ID

#### Изменение:
- `renameGroup(Long groupId, String newName)` - переименование группы
- `updateGroupDescription(Long groupId, String description)` - обновление описания
- `moveGroupToFolder(Long groupId, Long newFolderId)` - перемещение группы в другую папку

#### Удаление:
- `deleteGroup(Long groupId)` - удаление группы со всеми заметками

#### Служебные методы:
- `existsByNameAndFolderId(String name, Long folderId)` - проверка уникальности в папке
- `getNoteCountByGroupId(Long groupId)` - количество заметок в группе
- `findGroupsWithoutNotes()` - поиск пустых групп

### Бизнес-правила:
- Группа обязательно должна принадлежать существующей папке
- Название группы обязательно и должно быть уникальным в рамках папки
- Каскадное удаление: группа → заметки
- При перемещении проверяется уникальность имени в новой папке

## NoteService

### Основные методы:

#### Создание заметок:
- `createNote(Long groupId, String content, List<String> attachments, List<String> links, LocalDateTime scheduledAt)`
  - Аналог метода `onSendNote()` из старого контроллера
  - Проверяет существование группы
  - Валидирует содержание
  - Очищает списки вложений и ссылок от пустых значений

#### Получение и поиск:
- `getNotesByGroupId(Long groupId)` - заметки группы, отсортированные по дате создания
- `getNoteById(Long id)` - получение заметки по ID
- `searchNotesByContent(String contentPart)` - поиск по содержанию

#### Управление содержанием:
- `updateNoteContent(Long noteId, String content)` - обновление текста
- `updateNoteAttachments(Long noteId, List<String> attachments)` - обновление вложений
- `updateNoteLinks(Long noteId, List<String> links)` - обновление ссылок

#### Работа с вложениями и ссылками:
- `addAttachment(Long noteId, String attachment)` - добавление вложения
- `removeAttachment(Long noteId, String attachment)` - удаление вложения
- `addLink(Long noteId, String link)` - добавление ссылки
- `removeLink(Long noteId, String link)` - удаление ссылки

#### Расписание:
- `scheduleNote(Long noteId, LocalDateTime scheduledAt)` - установка напоминания
- `getScheduledNotesForDate(LocalDateTime date)` - заметки на дату
- `getOverdueScheduledNotes()` - просроченные заметки

#### Удаление:
- `deleteNote(Long noteId)` - удаление заметки
- `deleteNotesByGroupId(Long groupId)` - удаление всех заметок группы

#### Статистика:
- `getNoteStatistics()` - общая статистика [всего, запланированных, с вложениями, со ссылками]

### Бизнес-правила:
- Заметка обязательно должна принадлежать существующей группе
- Содержание заметки обязательно и не может быть пустым
- Списки вложений и ссылок автоматически очищаются от пустых значений
- Все операции с вложениями и ссылками валидируются
- Логика сериализации списков перенесена из репозитория в сервис

## Валидация и обработка ошибок

### Типы исключений:

#### IllegalArgumentException (бизнес-логика):
```java
// Пустое название
folderService.createFolder("", null);
// IllegalArgumentException: Название папки не может быть пустым

// Дублирующееся имя
folderService.createFolder("Существующая папка", null);
// IllegalArgumentException: Папка с названием 'Существующая папка' уже существует

// Пустое содержание заметки
noteService.createNote(groupId, "", null, null, null);
// IllegalArgumentException: Содержание заметки не может быть пустым
```

#### RuntimeException (системные ошибки):
```java
// Несуществующая сущность
folderService.renameFolder(999L, "Новое имя");
// RuntimeException: Папка с ID 999 не найдена

// Ошибка базы данных
folderService.createFolder("Имя", null);
// RuntimeException: Не удалось создать папку: connection timeout
```

### Обработка null значений:
- Все ID параметры проверяются на null
- Строки обрезаются (trim) и проверяются на пустоту
- Списки создаются пустыми, если передан null
- Пустые элементы удаляются из списков

## Транзакционность

### Уровни изоляции:
- `@Transactional` на уровне сервиса - управление транзакциями
- `@Transactional(readOnly = true)` для операций чтения - оптимизация
- Автоматический rollback при RuntimeException

### Каскадные операции:
```java
@Transactional
public void deleteFolder(Long folderId) {
    // Проверка существования
    Folder folder = folderRepository.findById(folderId)
            .orElseThrow(() -> new RuntimeException("Папка не найдена"));

    // Каскадное удаление через JPA
    folderRepository.deleteById(folderId);
    // Автоматически удаляются: группы и заметки
}
```

## Логирование

### Уровни логирования:
- **ERROR**: Критические ошибки, исключения
- **WARN**: Предупреждения, потенциальные проблемы
- **INFO**: Важные бизнес-операции (создание, удаление, переименование)
- **DEBUG**: Детальная информация для отладки

### Примеры логов:
```
INFO  - Создание новой заметки: groupId=1, contentLength=50, attachmentsCount=2
INFO  - Заметка создана успешно: id=123, groupId=1
ERROR - Ошибка при создании заметки в группе 1: connection timeout
DEBUG - Найдено 5 заметок в группе 1
```

## Тестирование

### Интеграционные тесты:
```java
@SpringBootTest
class ServiceIntegrationTest {

    @Autowired
    private FolderService folderService;

    @Autowired
    private GroupService groupService;

    @Autowired
    private NoteService noteService;

    @Test
    void testFullWorkflow() {
        // Создание папки → группы → заметки
        // Проверка каскадного удаления
        // Валидация бизнес-правил
    }
}
```

### Тестовые сценарии:
1. **Позитивные сценарии**: Создание, изменение, удаление сущностей
2. **Валидация**: Проверка всех бизнес-правил и исключений
3. **Каскадные операции**: Проверка автоматического удаления связанных сущностей
4. **Граничные случаи**: Null значения, пустые строки, дубликаты

## Производительность

### Оптимизации:
1. **ReadOnly транзакции** для операций чтения
2. **Ленивая загрузка** связанных сущностей
3. **Индексы** в базе данных для часто используемых полей
4. **Пагинация** для больших результатов

### Рекомендации:
- Использовать DTO для API чтобы избежать N+1 проблем
- Кешировать часто запрашиваемые данные
- Оптимизировать запросы с JOIN для связанных данных

## Следующие шаги

1. **Создание REST контроллеров** - HTTP API endpoints
2. **Создание DTO классов** - объекты для запросов/ответов
3. **Добавление Spring Security** - аутентификация и авторизация
4. **Кеширование** - Redis или Caffeine для часто используемых данных
5. **Аудит** - логирование изменений для аудита
6. **API документация** - Swagger/OpenAPI
