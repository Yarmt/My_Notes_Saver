package com.zametki.api.controller;

import com.zametki.api.dto.*;
import com.zametki.api.model.Group;
import com.zametki.api.service.GroupService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST контроллер для управления группами.
 * Предоставляет CRUD операции для групп заметок.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class GroupController {

    private final GroupService groupService;

    @Autowired
    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    /**
     * Получить группы папки.
     *
     * @param folderId идентификатор папки
     * @return список групп папки
     */
    @GetMapping("/folders/{folderId}/groups")
    public ResponseEntity<ApiResponse<List<GroupDTO>>> getGroupsByFolder(@PathVariable Long folderId) {
        List<Group> groups = groupService.getGroupsByFolderId(folderId);

        List<GroupDTO> groupDTOs = groups.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(
            ApiResponse.success("Группы папки успешно получены", groupDTOs)
        );
    }

    /**
     * Получить группу по ID.
     *
     * @param id идентификатор группы
     * @return группа
     */
    @GetMapping("/groups/{id}")
    public ResponseEntity<ApiResponse<GroupDTO>> getGroupById(@PathVariable Long id) {
        Group group = groupService.getGroupById(id);

        if (group == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Группа с ID " + id + " не найдена"));
        }

        GroupDTO groupDTO = convertToDTO(group);
        return ResponseEntity.ok(
            ApiResponse.success("Группа найдена", groupDTO)
        );
    }

    /**
     * Создать новую группу.
     *
     * @param request данные для создания группы
     * @return созданная группа
     */
    @PostMapping("/groups")
    public ResponseEntity<ApiResponse<GroupDTO>> createGroup(@Valid @RequestBody CreateGroupRequest request) {
        Group group = groupService.createGroup(
                request.getFolderId(),
                request.getName(),
                request.getDescription()
        );

        // Обновляем иконку, если указана
        if (request.getIconPath() != null) {
            group.setIconPath(request.getIconPath());
            // В реальном приложении здесь был бы вызов сервиса для обновления
        }

        GroupDTO groupDTO = convertToDTO(group);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Группа успешно создана", groupDTO));
    }

    /**
     * Обновить группу.
     *
     * @param id идентификатор группы
     * @param request данные для обновления
     * @return обновленная группа
     */
    @PutMapping("/groups/{id}")
    public ResponseEntity<ApiResponse<GroupDTO>> updateGroup(
            @PathVariable Long id,
            @Valid @RequestBody UpdateGroupRequest request) {

        // Переименовываем группу
        Group group = groupService.renameGroup(id, request.getName());

        // Обновляем описание, если указано
        if (request.getDescription() != null) {
            group = groupService.updateGroupDescription(id, request.getDescription());
        }

        // Обновляем иконку, если указана
        if (request.getIconPath() != null) {
            group.setIconPath(request.getIconPath());
            // В реальном приложении здесь был бы вызов сервиса для обновления
        }

        GroupDTO groupDTO = convertToDTO(group);
        return ResponseEntity.ok(
            ApiResponse.success("Группа успешно обновлена", groupDTO)
        );
    }

    /**
     * Удалить группу.
     *
     * @param id идентификатор группы
     * @return результат удаления
     */
    @DeleteMapping("/groups/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteGroup(@PathVariable Long id) {
        Group group = groupService.getGroupById(id);

        if (group == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Группа с ID " + id + " не найдена"));
        }

        groupService.deleteGroup(id);

        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.success("Группа успешно удалена"));
    }

    /**
     * Переместить группу в другую папку.
     *
     * @param id идентификатор группы
     * @param newFolderId идентификатор новой папки
     * @return обновленная группа
     */
    @PatchMapping("/groups/{id}/move")
    public ResponseEntity<ApiResponse<GroupDTO>> moveGroup(
            @PathVariable Long id,
            @RequestParam Long newFolderId) {

        Group group = groupService.moveGroupToFolder(id, newFolderId);
        GroupDTO groupDTO = convertToDTO(group);

        return ResponseEntity.ok(
            ApiResponse.success("Группа успешно перемещена", groupDTO)
        );
    }

    /**
     * Найти группы без заметок.
     *
     * @return список пустых групп
     */
    @GetMapping("/groups/empty")
    public ResponseEntity<ApiResponse<List<GroupDTO>>> getEmptyGroups() {
        List<Group> emptyGroups = groupService.findGroupsWithoutNotes();

        List<GroupDTO> groupDTOs = emptyGroups.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(
            ApiResponse.success("Найдено " + groupDTOs.size() + " пустых групп", groupDTOs)
        );
    }

    /**
     * Преобразование сущности Group в DTO.
     * Включает расчет статистики.
     */
    private GroupDTO convertToDTO(Group group) {
        GroupDTO dto = new GroupDTO(
                group.getId(),
                group.getFolder().getId(),
                group.getName(),
                group.getDescription(),
                group.getCreatedAt(),
                group.getUpdatedAt()
        );

        dto.setIconPath(group.getIconPath());

        // Добавляем статистику
        long notesCount = groupService.getNoteCountByGroupId(group.getId());
        dto.setNotesCount(notesCount);

        return dto;
    }
}




