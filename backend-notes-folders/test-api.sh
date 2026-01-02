#!/bin/bash

# Скрипт для тестирования REST API Zametki
# Запустите этот скрипт после запуска Spring Boot приложения

echo "=== Тестирование REST API Zametki ==="
echo "Убедитесь, что приложение запущено на http://localhost:8080"
echo ""

BASE_URL="http://localhost:8080/api"

# Функция для выполнения HTTP запросов
api_request() {
    local method=$1
    local url=$2
    local data=$3
    local description=$4

    echo ""
    echo "=== $description ==="
    echo "$method $url"

    if [ -n "$data" ]; then
        echo "Data: $data"
        response=$(curl -s -X $method -H "Content-Type: application/json" -d "$data" $url)
    else
        response=$(curl -s -X $method $url)
    fi

    # Проверяем успешность запроса
    if [ $? -eq 0 ]; then
        echo "✓ Запрос выполнен успешно"
        echo "Response:"
        echo "$response" | jq . 2>/dev/null || echo "$response"
    else
        echo "✗ Ошибка выполнения запроса"
    fi
}

# Тест 1: Проверка доступности API
api_request "GET" "http://localhost:8080/api/hello" "" "Проверка доступности API"

# Тест 2: Получить все папки (пустой список)
api_request "GET" "$BASE_URL/folders" "" "Получение списка папок (должен быть пустым)"

# Тест 3: Создать папку
api_request "POST" "$BASE_URL/folders" '{"name": "Тестовая папка", "iconPath": "/icons/folder.png"}' "Создание папки"

# Тест 4: Получить все папки (теперь должна быть одна)
api_request "GET" "$BASE_URL/folders" "" "Получение списка папок после создания"

# Тест 5: Создать группу в папке
api_request "POST" "$BASE_URL/groups" '{"folderId": 1, "name": "Тестовая группа", "description": "Группа для тестирования"}' "Создание группы"

# Тест 6: Получить группы папки
api_request "GET" "$BASE_URL/folders/1/groups" "" "Получение групп папки"

# Тест 7: Создать заметку
api_request "POST" "$BASE_URL/notes" '{
  "groupId": 1,
  "content": "Это тестовая заметка с вложениями и ссылками",
  "attachments": ["/files/document.pdf", "/files/image.jpg"],
  "links": ["https://example.com", "https://google.com"],
  "scheduledAt": "2025-12-26T10:00:00"
}' "Создание заметки с вложениями и расписанием"

# Тест 8: Получить заметки группы
api_request "GET" "$BASE_URL/groups/1/notes" "" "Получение заметок группы"

# Тест 9: Поиск заметок
api_request "GET" "$BASE_URL/notes/search?query=тестовая" "" "Поиск заметок по содержанию"

# Тест 10: Получить статистику
api_request "GET" "$BASE_URL/notes/statistics" "" "Получение статистики"

# Тест 11: Обновить заметку
api_request "PUT" "$BASE_URL/notes/1" '{"content": "Обновленное содержание заметки"}' "Обновление заметки"

# Тест 12: Добавить вложение
api_request "POST" "$BASE_URL/notes/1/attachments" '"/files/new_file.pdf"' "Добавление вложения"

# Тест 13: Получить заметку по ID
api_request "GET" "$BASE_URL/notes/1" "" "Получение заметки по ID"

# Тест 14: Тест валидации - пустое имя папки
api_request "POST" "$BASE_URL/folders" '{"name": ""}' "Тест валидации - пустое имя папки"

# Тест 15: Тест ошибки - несуществующая папка
api_request "GET" "$BASE_URL/folders/999" "" "Тест ошибки - несуществующая папка"

echo ""
echo "=== Тестирование завершено ==="
echo "Проверьте логи приложения для дополнительной информации"




