# REST API Zametki - Документация

## Обзор

REST API предоставляет полный набор эндпоинтов для управления заметками, группами и папками. API построен на принципах REST, использует JSON для обмена данными и включает валидацию, обработку ошибок и CORS поддержку.

## Базовая информация

- **Базовый URL**: `http://localhost:8080/api`
- **Формат данных**: JSON
- **Аутентификация**: Пока не реализована (для будущих версий)
- **CORS**: Настроен для `localhost:5173`, `localhost:3000`

## Стандартные ответы API

### Успешный ответ
```json
{
  "success": true,
  "message": "Операция выполнена успешно",
  "data": { ... },
  "timestamp": "2025-12-25T17:30:00"
}
```

### Ответ с ошибкой
```json
{
  "success": false,
  "message": "Описание ошибки",
  "timestamp": "2025-12-25T17:30:00"
}
```

### Ответ с ошибкой валидации
```json
{
  "success": false,
  "message": "Ошибка валидации данных",
  "data": {
    "fieldName": "Описание ошибки поля"
  },
  "timestamp": "2025-12-25T17:30:00"
}
```

## HTTP статус коды

- `200 OK` - Успешная операция
- `201 Created` - Ресурс создан
- `204 No Content` - Ресурс удален
- `400 Bad Request` - Ошибка валидации или некорректные данные
- `404 Not Found` - Ресурс не найден
- `500 Internal Server Error` - Внутренняя ошибка сервера

## Папки (Folders)

### Получить все папки
```
GET /api/folders
```

**Ответ:**
```json
{
  "success": true,
  "message": "Папки успешно получены",
  "data": [
    {
      "id": 1,
      "name": "Работа",
      "iconPath": "/icons/work.png",
      "createdAt": "2025-12-25T10:00:00",
      "updatedAt": "2025-12-25T15:30:00",
      "groupsCount": 3,
      "notesCount": 15
    }
  ]
}
```

### Получить папку по ID
```
GET /api/folders/{id}
```

### Создать папку
```
POST /api/folders
Content-Type: application/json

{
  "name": "Новая папка",
  "iconPath": "/icons/folder.png"
}
```

**Валидация:**
- `name` - обязательно, не пустое, макс. 255 символов
- `iconPath` - опционально, макс. 500 символов

### Обновить папку
```
PUT /api/folders/{id}
Content-Type: application/json

{
  "name": "Обновленное название",
  "iconPath": "/icons/updated.png"
}
```

### Удалить папку
```
DELETE /api/folders/{id}
```
**Внимание:** Каскадно удаляет все группы и заметки в папке!

## Группы (Groups)

### Получить группы папки
```
GET /api/folders/{folderId}/groups
```

**Ответ:**
```json
{
  "success": true,
  "message": "Группы папки успешно получены",
  "data": [
    {
      "id": 1,
      "folderId": 1,
      "name": "Важные задачи",
      "description": "Группа для важных задач",
      "iconPath": "/icons/important.png",
      "createdAt": "2025-12-25T11:00:00",
      "updatedAt": "2025-12-25T14:00:00",
      "notesCount": 5
    }
  ]
}
```

### Получить группу по ID
```
GET /api/groups/{id}
```

### Создать группу
```
POST /api/groups
Content-Type: application/json

{
  "folderId": 1,
  "name": "Новая группа",
  "description": "Описание группы",
  "iconPath": "/icons/group.png"
}
```

**Валидация:**
- `folderId` - обязательно, папка должна существовать
- `name` - обязательно, не пустое, макс. 255 символов, уникально в папке

### Обновить группу
```
PUT /api/groups/{id}
Content-Type: application/json

{
  "name": "Обновленное название",
  "description": "Обновленное описание",
  "iconPath": "/icons/updated.png"
}
```

### Переместить группу в другую папку
```
PATCH /api/groups/{id}/move?newFolderId={newFolderId}
```

### Найти пустые группы
```
GET /api/groups/empty
```

### Удалить группу
```
DELETE /api/groups/{id}
```
**Внимание:** Каскадно удаляет все заметки в группе!

## Заметки (Notes)

### Получить заметки группы
```
GET /api/groups/{groupId}/notes
```

**Ответ:**
```json
{
  "success": true,
  "message": "Заметки группы успешно получены",
  "data": [
    {
      "id": 1,
      "groupId": 1,
      "content": "Текст заметки",
      "attachments": ["/files/doc.pdf", "/files/image.jpg"],
      "links": ["https://example.com", "https://google.com"],
      "createdAt": "2025-12-25T12:00:00",
      "updatedAt": "2025-12-25T13:00:00",
      "scheduledAt": "2025-12-26T10:00:00",
      "isScheduled": true
    }
  ]
}
```

### Получить заметку по ID
```
GET /api/notes/{id}
```

### Создать заметку
```
POST /api/notes
Content-Type: application/json

{
  "groupId": 1,
  "content": "Текст новой заметки",
  "attachments": ["/files/document.pdf"],
  "links": ["https://example.com"],
  "scheduledAt": "2025-12-26T10:00:00"
}
```

**Валидация:**
- `groupId` - обязательно, группа должна существовать
- `content` - обязательно, не пустое
- `attachments` - опционально, массив строк
- `links` - опционально, массив строк
- `scheduledAt` - опционально, ISO дата-время

### Обновить заметку
```
PUT /api/notes/{id}
Content-Type: application/json

{
  "content": "Обновленный текст",
  "attachments": ["/files/new.pdf"],
  "links": ["https://newlink.com"],
  "scheduledAt": "2025-12-27T10:00:00"
}
```

### Обновить только содержание
```
PATCH /api/notes/{id}/content
Content-Type: text/plain

Обновленный текст заметки
```

### Работа с вложениями

#### Добавить вложение
```
POST /api/notes/{id}/attachments
Content-Type: text/plain

/files/new_attachment.pdf
```

#### Удалить вложение
```
DELETE /api/notes/{id}/attachments
Content-Type: text/plain

/files/old_attachment.pdf
```

### Работа со ссылками

#### Добавить ссылку
```
POST /api/notes/{id}/links
Content-Type: text/plain

https://newlink.com
```

#### Удалить ссылку
```
DELETE /api/notes/{id}/links
Content-Type: text/plain

https://oldlink.com
```

### Работа с расписанием

#### Установить расписание
```
PATCH /api/notes/{id}/schedule?scheduledAt=2025-12-26T10:00:00
```

#### Отменить расписание
```
DELETE /api/notes/{id}/schedule
```

### Удалить заметку
```
DELETE /api/notes/{id}
```

### Поиск заметок
```
GET /api/notes/search?query=важная информация
```

### Запланированные заметки

#### На конкретную дату
```
GET /api/notes/scheduled?date=2025-12-26T10:00:00
```

#### Просроченные
```
GET /api/notes/overdue
```

### Статистика
```
GET /api/notes/statistics
```

**Ответ:**
```json
{
  "success": true,
  "message": "Статистика успешно получена",
  "data": {
    "totalFolders": 0,
    "totalGroups": 0,
    "totalNotes": 25,
    "scheduledNotes": 5,
    "notesWithAttachments": 8,
    "notesWithLinks": 12,
    "overdueNotes": 2
  }
}
```

## Примеры использования

### JavaScript (React/Vue)

```javascript
// Создание папки
const createFolder = async (name) => {
  const response = await fetch('/api/folders', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ name })
  });
  return response.json();
};

// Получение заметок группы
const getNotes = async (groupId) => {
  const response = await fetch(`/api/groups/${groupId}/notes`);
  return response.json();
};

// Создание заметки с расписанием
const createNote = async (groupId, content, scheduledAt) => {
  const response = await fetch('/api/notes', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      groupId,
      content,
      scheduledAt: scheduledAt.toISOString()
    })
  });
  return response.json();
};
```

### cURL примеры

```bash
# Создание папки
curl -X POST http://localhost:8080/api/folders \
  -H "Content-Type: application/json" \
  -d '{"name": "Рабочие материалы"}'

# Получение групп папки
curl http://localhost:8080/api/folders/1/groups

# Создание заметки
curl -X POST http://localhost:8080/api/notes \
  -H "Content-Type: application/json" \
  -d '{
    "groupId": 1,
    "content": "Важная заметка",
    "attachments": ["/files/document.pdf"],
    "scheduledAt": "2025-12-26T10:00:00"
  }'

# Поиск заметок
curl "http://localhost:8080/api/notes/search?query=важная"
```

## Обработка ошибок

API предоставляет детальную информацию об ошибках:

```json
// Валидационная ошибка
{
  "success": false,
  "message": "Ошибка валидации данных",
  "data": {
    "name": "Название не может быть пустым",
    "folderId": "ID папки обязателен"
  }
}

// Бизнес-логика ошибка
{
  "success": false,
  "message": "Группа с названием 'Важные' уже существует в этой папке"
}

// Системная ошибка
{
  "success": false,
  "message": "Внутренняя ошибка сервера: connection timeout"
}
```

## Ограничения и валидация

- **Папки**: Название 1-255 символов, уникальное
- **Группы**: Название 1-255 символов, уникальное в папке
- **Заметки**: Содержание обязательно, вложения/ссылки - массивы строк
- **Даты**: Формат ISO 8601 (2025-12-25T10:00:00)
- **CORS**: Только для доверенных origins

## Будущие улучшения

1. **Аутентификация и авторизация** (JWT, OAuth)
2. **Пагинация** для больших списков
3. **Фильтры и сортировка** в запросах
4. **Кеширование** часто запрашиваемых данных
5. **WebSocket** для real-time обновлений
6. **API versioning** (v1, v2)
7. **Swagger документация** в коде




