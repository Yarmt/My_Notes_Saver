# Скрипт для тестирования REST API Zametki
# Запустите этот скрипт после запуска Spring Boot приложения

Write-Host "=== Тестирование REST API Zametki ===" -ForegroundColor Cyan
Write-Host "Убедитесь, что приложение запущено на http://localhost:8080" -ForegroundColor Yellow
Write-Host ""

$baseUrl = "http://localhost:8080/api"

# Функция для выполнения HTTP запросов
function Invoke-ApiRequest {
    param(
        [string]$Method,
        [string]$Uri,
        [string]$Body = $null,
        [string]$Description
    )

    Write-Host "$Description" -ForegroundColor Green
    Write-Host "$Method $Uri" -ForegroundColor Gray

    try {
        $params = @{
            Uri = $Uri
            Method = $Method
            ContentType = "application/json"
        }

        if ($Body) {
            $params.Body = $Body
        }

        $response = Invoke-RestMethod @params
        Write-Host "✓ Успешно" -ForegroundColor Green

        if ($response.PSObject.Properties.Name -contains 'data') {
            $response.data | ConvertTo-Json -Depth 3
        } else {
            $response | ConvertTo-Json -Depth 3
        }

    } catch {
        Write-Host "✗ Ошибка: $($_.Exception.Message)" -ForegroundColor Red
        if ($_.Exception.Response) {
            try {
                $errorContent = $_.Exception.Response.GetResponseStream()
                $reader = New-Object System.IO.StreamReader($errorContent)
                $reader.ReadToEnd()
            } catch {
                "Не удалось прочитать тело ошибки"
            }
        }
    }

    Write-Host ""
}

# Тест 1: Получить все папки (пустой список)
Invoke-ApiRequest -Method GET -Uri "$baseUrl/folders" -Description "1. Получение списка папок (должен быть пустым)"

# Тест 2: Создать папку
$folderData = @{
    name = "Тестовая папка"
    iconPath = "/icons/folder.png"
} | ConvertTo-Json

Invoke-ApiRequest -Method POST -Uri "$baseUrl/folders" -Body $folderData -Description "2. Создание папки"

# Тест 3: Получить все папки (теперь должна быть одна)
Invoke-ApiRequest -Method GET -Uri "$baseUrl/folders" -Description "3. Получение списка папок после создания"

# Тест 4: Создать группу в папке
$groupData = @{
    folderId = 1
    name = "Тестовая группа"
    description = "Группа для тестирования"
} | ConvertTo-Json

Invoke-ApiRequest -Method POST -Uri "$baseUrl/groups" -Body $groupData -Description "4. Создание группы"

# Тест 5: Получить группы папки
Invoke-ApiRequest -Method GET -Uri "$baseUrl/folders/1/groups" -Description "5. Получение групп папки"

# Тест 6: Создать заметку
$noteData = @{
    groupId = 1
    content = "Это тестовая заметка с вложениями и ссылками"
    attachments = @("/files/document.pdf", "/files/image.jpg")
    links = @("https://example.com", "https://google.com")
    scheduledAt = "2025-12-26T10:00:00"
} | ConvertTo-Json

Invoke-ApiRequest -Method POST -Uri "$baseUrl/notes" -Body $noteData -Description "6. Создание заметки с вложениями и расписанием"

# Тест 7: Получить заметки группы
Invoke-ApiRequest -Method GET -Uri "$baseUrl/groups/1/notes" -Description "7. Получение заметок группы"

# Тест 8: Поиск заметок
Invoke-ApiRequest -Method GET -Uri "$baseUrl/notes/search?query=тестовая" -Description "8. Поиск заметок по содержанию"

# Тест 9: Получить статистику
Invoke-ApiRequest -Method GET -Uri "$baseUrl/notes/statistics" -Description "9. Получение статистики"

# Тест 10: Обновить заметку
$updateData = @{
    content = "Обновленное содержание заметки"
} | ConvertTo-Json

Invoke-ApiRequest -Method PUT -Uri "$baseUrl/notes/1" -Body $updateData -Description "10. Обновление заметки"

# Тест 11: Добавить вложение
Invoke-ApiRequest -Method POST -Uri "$baseUrl/notes/1/attachments" -Body '"/files/new_file.pdf"' -Description "11. Добавление вложения"

# Тест 12: Получить заметку по ID
Invoke-ApiRequest -Method GET -Uri "$baseUrl/notes/1" -Description "12. Получение заметки по ID"

# Тест 13: Тест валидации - пустое имя папки
$invalidFolderData = @{
    name = ""
} | ConvertTo-Json

Invoke-ApiRequest -Method POST -Uri "$baseUrl/folders" -Body $invalidFolderData -Description "13. Тест валидации - пустое имя папки"

# Тест 14: Тест ошибки - несуществующая папка
Invoke-ApiRequest -Method GET -Uri "$baseUrl/folders/999" -Description "14. Тест ошибки - несуществующая папка"

Write-Host "=== Тестирование завершено ===" -ForegroundColor Cyan
Write-Host "Проверьте логи приложения для дополнительной информации" -ForegroundColor Yellow




