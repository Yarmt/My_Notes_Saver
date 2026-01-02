# Тестирование REST API Zametki

## Подготовка к тестированию

### 1. Запуск приложения

**Требования:**
- Java 17+ (рекомендуется)
- Maven 3.6+

**Запуск:**
```bash
cd zametki-api
mvn spring-boot:run
```

Приложение запустится на `http://localhost:8080`

### 2. Проверка работоспособности

Откройте браузер и перейдите: http://localhost:8080/api/hello

Ожидаемый ответ:
```json
{
  "success": true,
  "message": "Hello from Zametki API!",
  "timestamp": "2025-12-25T17:30:00"
}
```

## Ручное тестирование API

### Использование PowerShell скрипта

1. Запустите приложение
2. Откройте PowerShell в корневой директории проекта
3. Запустите скрипт тестирования:

```powershell
.\test-api.ps1
```

Скрипт выполнит комплексное тестирование всех основных функций API.

### Использование cURL

#### Создание папки:
```bash
curl -X POST http://localhost:8080/api/folders \
  -H "Content-Type: application/json" \
  -d '{"name": "Рабочие материалы", "iconPath": "/icons/work.png"}'
```

#### Создание группы:
```bash
curl -X POST http://localhost:8080/api/groups \
  -H "Content-Type: application/json" \
  -d '{
    "folderId": 1,
    "name": "Важные задачи",
    "description": "Группа для срочных задач"
  }'
```

#### Создание заметки:
```bash
curl -X POST http://localhost:8080/api/notes \
  -H "Content-Type: application/json" \
  -d '{
    "groupId": 1,
    "content": "Подготовить презентацию к совещанию",
    "attachments": ["/files/presentation.pdf", "/files/notes.txt"],
    "links": ["https://docs.google.com/presentation", "https://meeting.com"],
    "scheduledAt": "2025-12-26T10:00:00"
  }'
```

#### Получение данных:
```bash
# Все папки
curl http://localhost:8080/api/folders

# Группы папки
curl http://localhost:8080/api/folders/1/groups

# Заметки группы
curl http://localhost:8080/api/groups/1/notes

# Статистика
curl http://localhost:8080/api/notes/statistics
```

### Использование Postman/Insomnia

Импортируйте следующие запросы:

#### 1. Получить все папки
```
GET http://localhost:8080/api/folders
```

#### 2. Создать папку
```
POST http://localhost:8080/api/folders
Content-Type: application/json

{
  "name": "Проект Alpha",
  "iconPath": "/icons/project.png"
}
```

#### 3. Создать группу
```
POST http://localhost:8080/api/groups
Content-Type: application/json

{
  "folderId": 1,
  "name": "Backend разработка",
  "description": "Задачи по разработке серверной части"
}
```

#### 4. Создать заметку
```
POST http://localhost:8080/api/notes
Content-Type: application/json

{
  "groupId": 1,
  "content": "Реализовать REST API для управления заметками",
  "attachments": ["/docs/api-spec.pdf"],
  "links": ["https://github.com/project/issues/123"],
  "scheduledAt": "2025-12-28T14:00:00"
}
```

#### 5. Поиск заметок
```
GET http://localhost:8080/api/notes/search?query=REST
```

#### 6. Запланированные заметки
```
GET http://localhost:8080/api/notes/scheduled?date=2025-12-26T10:00:00
```

#### 7. Просроченные заметки
```
GET http://localhost:8080/api/notes/overdue
```

## Автоматическое тестирование

### Запуск интеграционных тестов

```bash
cd zametki-api
mvn test
```

### Запуск отдельных тестов

```bash
# Все тесты
mvn test

# Конкретный тест
mvn test -Dtest=FolderControllerIntegrationTest

# С отладочной информацией
mvn test -Dtest=ServiceIntegrationTest -DforkCount=1 -DreuseForks=false
```

## Проверка базы данных

### H2 Console

Во время работы приложения доступна H2 консоль:
- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:zametki`
- Username: `sa`
- Password: `password`

### Проверка таблиц

В H2 Console выполните:
```sql
SHOW TABLES;

SELECT * FROM folders;
SELECT * FROM groups;
SELECT * FROM notes;
SELECT * FROM note_attachments;
SELECT * FROM note_links;
```

## Ожидаемые результаты тестирования

### Успешные операции:
- ✅ HTTP 200/201 для успешных запросов
- ✅ Корректная структура JSON ответа
- ✅ Правильные данные в ответах
- ✅ Каскадное удаление работает
- ✅ Валидация входных данных

### Обработка ошибок:
- ❌ HTTP 400 для ошибок валидации
- ❌ HTTP 404 для несуществующих ресурсов
- ❌ HTTP 500 для системных ошибок
- ❌ Структурированные сообщения об ошибках

## Распространенные проблемы

### Приложение не запускается:
1. Проверьте версию Java (минимум 17)
2. Проверьте, что порт 8080 свободен
3. Проверьте логи приложения на ошибки

### API возвращает ошибки:
1. Проверьте правильность JSON в запросах
2. Проверьте ID существующих ресурсов
3. Проверьте логи приложения

### CORS ошибки:
1. Убедитесь, что фронтенд запускается на разрешенном порту (5173, 3000)
2. Проверьте настройки CORS в WebConfig.java

## Производительность

### Нагрузочное тестирование

Используйте Apache Bench или JMeter для тестирования производительности:

```bash
# Простой нагрузочный тест
ab -n 1000 -c 10 http://localhost:8080/api/folders
```

### Метрики приложения

Spring Boot Actuator предоставляет метрики:
- http://localhost:8080/actuator/health
- http://localhost:8080/actuator/metrics
- http://localhost:8080/actuator/info

## Логирование

Логи приложения пишутся в консоль. Уровни логирования:
- INFO: основные операции
- DEBUG: детальная информация
- ERROR: ошибки
- WARN: предупреждения

Для просмотра детальных логов добавьте в application.properties:
```
logging.level.com.zametki.api=DEBUG
```

## Завершение тестирования

1. Остановите приложение (Ctrl+C)
2. Проверьте логи на наличие ошибок
3. Очистите тестовые данные в базе (если необходимо)

## Следующие шаги

После успешного тестирования API готово к:
1. Интеграции с фронтендом (React/Vue)
2. Добавлению аутентификации
3. Оптимизации производительности
4. Добавлению кеширования




