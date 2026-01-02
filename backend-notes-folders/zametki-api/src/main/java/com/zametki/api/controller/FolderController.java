package com.zametki.api.controller;

import com.zametki.api.dto.ApiResponse;
import com.zametki.api.dto.CreateFolderRequest;
import com.zametki.api.dto.FolderDTO;
import com.zametki.api.dto.UpdateFolderRequest;
import com.zametki.api.model.Folder;
import com.zametki.api.service.FolderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST контроллер для управления папками.
 * Предоставляет CRUD операции для папок.
 */
@RestController
@RequestMapping("/api/folders")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class FolderController {

    private final FolderService folderService;

    @Autowired
    public FolderController(FolderService folderService) {
        this.folderService = folderService;
    }

    /**
     * Получить все папки.
     *
     * @return список всех папок с статистикой
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<FolderDTO>>> getAllFolders() {
        List<Folder> folders = folderService.getAllFolders();

        List<FolderDTO> folderDTOs = folders.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(
            ApiResponse.success("Папки успешно получены", folderDTOs)
        );
    }

    /**
     * Получить папку по ID.
     *
     * @param id идентификатор папки
     * @return папка с статистикой
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FolderDTO>> getFolderById(@PathVariable Long id) {
        Folder folder = folderService.getFolderById(id);

        if (folder == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Папка с ID " + id + " не найдена"));
        }

        FolderDTO folderDTO = convertToDTO(folder);
        return ResponseEntity.ok(
            ApiResponse.success("Папка найдена", folderDTO)
        );
    }

    /**
     * Создать новую папку.
     *
     * @param request данные для создания папки
     * @return созданная папка
     */
    @PostMapping
    public ResponseEntity<ApiResponse<FolderDTO>> createFolder(@Valid @RequestBody CreateFolderRequest request) {
        Folder folder = folderService.createFolder(request.getName(), request.getIconPath());
        FolderDTO folderDTO = convertToDTO(folder);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Папка успешно создана", folderDTO));
    }

    /**
     * Обновить папку.
     *
     * @param id идентификатор папки
     * @param request данные для обновления
     * @return обновленная папка
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<FolderDTO>> updateFolder(
            @PathVariable Long id,
            @Valid @RequestBody UpdateFolderRequest request) {

        Folder folder = folderService.renameFolder(id, request.getName());

        // Обновляем иконку, если она указана
        if (request.getIconPath() != null) {
            folder.setIconPath(request.getIconPath());
            // В реальном приложении здесь был бы вызов сервиса для обновления
        }

        FolderDTO folderDTO = convertToDTO(folder);
        return ResponseEntity.ok(
            ApiResponse.success("Папка успешно обновлена", folderDTO)
        );
    }

    /**
     * Удалить папку.
     *
     * @param id идентификатор папки
     * @return результат удаления
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteFolder(@PathVariable Long id) {
        Folder folder = folderService.getFolderById(id);

        if (folder == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Папка с ID " + id + " не найдена"));
        }

        folderService.deleteFolder(id);

        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.success("Папка успешно удалена"));
    }

    /**
     * Преобразование сущности Folder в DTO.
     * Включает расчет статистики.
     */
    private FolderDTO convertToDTO(Folder folder) {
        FolderDTO dto = new FolderDTO(
                folder.getId(),
                folder.getName(),
                folder.getIconPath(),
                folder.getCreatedAt(),
                folder.getUpdatedAt()
        );

        // Добавляем статистику
        long[] stats = folderService.getFolderStatistics(folder.getId());
        dto.setGroupsCount(stats[0]);
        dto.setNotesCount(stats[1]);

        return dto;
    }
}




