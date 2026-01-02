# JPA Entity модели для Zametki API

## Обзор

На основе анализа старого проекта Zametki были созданы следующие JPA Entity классы:

- **Folder** - папки для группировки групп заметок
- **Group** - группы заметок внутри папок
- **Note** - заметки с содержанием, вложениями и ссылками
- **NoteJson** - альтернативная версия Note с JSON сериализацией

## Структура связей

```
Folder (1) ──── (N) Group (1) ──── (N) Note
   │                │                │
   ├── id           ├── id           ├── id
   ├── name         ├── folder_id    ├── group_id
   ├── icon_path    ├── name         ├── content
   ├── created_at   ├── description  ├── attachments*
   ├── updated_at   └── ...          ├── links*
   └── groups[]                     ├── scheduled_at
                                    ├── is_scheduled
                                    └── ...
```

## Folder Entity

### Основные поля:
- `id` (Long) - первичный ключ, автоинкремент
- `name` (String) - название папки, обязательное, макс. 255 символов
- `iconPath` (String) - путь к иконке, макс. 500 символов
- `createdAt` (LocalDateTime) - дата создания, автоматически устанавливается
- `updatedAt` (LocalDateTime) - дата обновления, автоматически обновляется

### Связи:
- `@OneToMany` с Group (cascade = ALL, orphanRemoval = true)

### Валидация:
- `name` не может быть пустым
- `name` не может превышать 255 символов
- `iconPath` не может превышать 500 символов

## Group Entity

### Основные поля:
- `id` (Long) - первичный ключ, автоинкремент
- `folder` (Folder) - ссылка на родительскую папку, обязательная
- `name` (String) - название группы, обязательное, макс. 255 символов
- `iconPath` (String) - путь к иконке, макс. 500 символов
- `description` (String) - описание группы, макс. 1000 символов
- `createdAt` (LocalDateTime) - дата создания
- `updatedAt` (LocalDateTime) - дата обновления

### Связи:
- `@ManyToOne` с Folder
- `@OneToMany` с Note (cascade = ALL, orphanRemoval = true, @OrderBy createdAt DESC)

### Валидация:
- `folder` не может быть null
- `name` не может быть пустым

## Note Entity (@ElementCollection версия)

### Основные поля:
- `id` (Long) - первичный ключ, автоинкремент
- `group` (Group) - ссылка на группу, обязательная
- `content` (String) - содержание заметки, обязательное, TEXT поле
- `attachments` (List<String>) - список вложений (отдельная таблица note_attachments)
- `links` (List<String>) - список ссылок (отдельная таблица note_links)
- `createdAt` (LocalDateTime) - дата создания
- `updatedAt` (LocalDateTime) - дата обновления
- `scheduledAt` (LocalDateTime) - дата/время напоминания
- `isScheduled` (Boolean) - флаг запланированной заметки

### Связи:
- `@ManyToOne` с Group
- `@ElementCollection` для attachments и links

### Особенности:
- Списки attachments и links хранятся в отдельных таблицах
- Поддержка расписания заметок
- Вспомогательные методы для работы со списками

## NoteJson Entity (JSON версия)

### Отличия от Note:
- Использует `@Convert(converter = JsonToListConverter.class)` вместо `@ElementCollection`
- Списки attachments и links хранятся как JSON в одном поле базы данных
- Аналогичная функциональность, но другой способ хранения

## JsonToListConverter

### Назначение:
JPA AttributeConverter для преобразования `List<String>` ↔ JSON строка

### Особенности:
- Преобразует пустые списки в `"[]"`
- Обрабатывает null значения
- В случае ошибки десериализации возвращает пустой список
- Поддерживает обратную совместимость с обычными строками

## Использование

### Создание папки с группами и заметками:

```java
// Создание папки
Folder folder = new Folder("Мои заметки");
folder.setIconPath("/icons/folder.png");

// Создание группы
Group group = new Group("Важные", "Группа для важных заметок", folder);
folder.addGroup(group);

// Создание заметки
Note note = new Note("Содержание заметки", group);
note.addAttachment("/files/document.pdf");
note.addLink("https://example.com");
note.setScheduledAt(LocalDateTime.now().plusDays(1));

group.addNote(note);
```

### Работа с JSON версией:

```java
NoteJson noteJson = new NoteJson("JSON заметка", group);
noteJson.setAttachments(Arrays.asList("file1.pdf", "file2.docx"));
noteJson.setLinks(Arrays.asList("https://site1.com", "https://site2.com"));
```

## Схема базы данных

### Таблицы:
- `folders` - папки
- `groups` - группы
- `notes` - заметки (@ElementCollection)
- `note_attachments` - вложения заметок
- `note_links` - ссылки заметок
- `notes_json` - заметки (JSON версия)

### Миграции:
При первом запуске Hibernate автоматически создаст таблицы на основе аннотаций JPA.

## Тестирование

Создан тест для JsonToListConverter, проверяющий:
- Сериализацию пустых списков
- Десериализацию JSON массивов
- Обработку ошибок
- Круговая конвертация (туда-обратно)

## Следующие шаги

1. Создание Repository интерфейсов
2. Создание Service классов
3. Создание REST контроллеров
4. Настройка Spring Security (при необходимости)
5. Создание DTO классов для API
6. Добавление Swagger документации




