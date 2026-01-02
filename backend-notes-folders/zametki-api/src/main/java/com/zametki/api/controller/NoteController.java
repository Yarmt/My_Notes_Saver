package com.zametki.api.controller;

import com.zametki.api.dto.*;
import com.zametki.api.model.Note;
import com.zametki.api.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST контроллер для управления заметками.
 * Предоставляет CRUD операции и расширенные функции для заметок.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class NoteController {

    private final NoteService noteService;

    @Autowired
    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    /**
     * Получить заметки группы.
     *
     * @param groupId идентификатор группы
     * @return список заметок группы
     */
    @GetMapping("/groups/{groupId}/notes")
    public ResponseEntity<ApiResponse<List<NoteDTO>>> getNotesByGroup(@PathVariable Long groupId) {
        List<Note> notes = noteService.getNotesByGroupId(groupId);

        List<NoteDTO> noteDTOs = notes.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(
            ApiResponse.success("Заметки группы успешно получены", noteDTOs)
        );
    }

    /**
     * Получить заметку по ID.
     *
     * @param id идентификатор заметки
     * @return заметка
     */
    @GetMapping("/notes/{id}")
    public ResponseEntity<ApiResponse<NoteDTO>> getNoteById(@PathVariable Long id) {
        Note note = noteService.getNoteById(id);

        if (note == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Заметка с ID " + id + " не найдена"));
        }

        NoteDTO noteDTO = convertToDTO(note);
        return ResponseEntity.ok(
            ApiResponse.success("Заметка найдена", noteDTO)
        );
    }

    /**
     * Создать новую заметку.
     *
     * @param request данные для создания заметки
     * @return созданная заметка
     */
    @PostMapping("/notes")
    public ResponseEntity<ApiResponse<NoteDTO>> createNote(@Valid @RequestBody CreateNoteRequest request) {
        Note note = noteService.createNote(
                request.getGroupId(),
                request.getContent(),
                request.getAttachments(),
                request.getLinks(),
                request.getScheduledAt()
        );

        NoteDTO noteDTO = convertToDTO(note);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Заметка успешно создана", noteDTO));
    }

    /**
     * Обновить заметку.
     *
     * @param id идентификатор заметки
     * @param request данные для обновления
     * @return обновленная заметка
     */
    @PutMapping("/notes/{id}")
    public ResponseEntity<ApiResponse<NoteDTO>> updateNote(
            @PathVariable Long id,
            @Valid @RequestBody UpdateNoteRequest request) {

        Note note = null;

        // Обновляем содержание, если указано
        if (request.getContent() != null) {
            note = noteService.updateNoteContent(id, request.getContent());
        }

        // Обновляем вложения, если указаны
        if (request.getAttachments() != null) {
            note = noteService.updateNoteAttachments(id, request.getAttachments());
        }

        // Обновляем ссылки, если указаны
        if (request.getLinks() != null) {
            note = noteService.updateNoteLinks(id, request.getLinks());
        }

        // Устанавливаем расписание, если указано
        if (request.getScheduledAt() != null) {
            note = noteService.scheduleNote(id, request.getScheduledAt());
        }

        // Если ничего не обновлялось, получаем текущую заметку
        if (note == null) {
            note = noteService.getNoteById(id);
            if (note == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Заметка с ID " + id + " не найдена"));
            }
        }

        NoteDTO noteDTO = convertToDTO(note);
        return ResponseEntity.ok(
            ApiResponse.success("Заметка успешно обновлена", noteDTO)
        );
    }

    /**
     * Обновить только содержание заметки.
     *
     * @param id идентификатор заметки
     * @param content новое содержание
     * @return обновленная заметка
     */
    @PatchMapping("/notes/{id}/content")
    public ResponseEntity<ApiResponse<NoteDTO>> updateNoteContent(
            @PathVariable Long id,
            @RequestBody String content) {

        Note note = noteService.updateNoteContent(id, content);
        NoteDTO noteDTO = convertToDTO(note);

        return ResponseEntity.ok(
            ApiResponse.success("Содержание заметки обновлено", noteDTO)
        );
    }

    /**
     * Добавить вложение к заметке.
     *
     * @param id идентификатор заметки
     * @param attachment путь к вложению
     * @return обновленная заметка
     */
    @PostMapping("/notes/{id}/attachments")
    public ResponseEntity<ApiResponse<NoteDTO>> addAttachment(
            @PathVariable Long id,
            @RequestBody String attachment) {

        Note note = noteService.addAttachment(id, attachment);
        NoteDTO noteDTO = convertToDTO(note);

        return ResponseEntity.ok(
            ApiResponse.success("Вложение добавлено к заметке", noteDTO)
        );
    }

    /**
     * Удалить вложение из заметки.
     *
     * @param id идентификатор заметки
     * @param attachment путь к вложению
     * @return обновленная заметка
     */
    @DeleteMapping("/notes/{id}/attachments")
    public ResponseEntity<ApiResponse<NoteDTO>> removeAttachment(
            @PathVariable Long id,
            @RequestBody String attachment) {

        Note note = noteService.removeAttachment(id, attachment);
        NoteDTO noteDTO = convertToDTO(note);

        return ResponseEntity.ok(
            ApiResponse.success("Вложение удалено из заметки", noteDTO)
        );
    }

    /**
     * Добавить ссылку к заметке.
     *
     * @param id идентификатор заметки
     * @param link URL ссылки
     * @return обновленная заметка
     */
    @PostMapping("/notes/{id}/links")
    public ResponseEntity<ApiResponse<NoteDTO>> addLink(
            @PathVariable Long id,
            @RequestBody String link) {

        Note note = noteService.addLink(id, link);
        NoteDTO noteDTO = convertToDTO(note);

        return ResponseEntity.ok(
            ApiResponse.success("Ссылка добавлена к заметке", noteDTO)
        );
    }

    /**
     * Удалить ссылку из заметки.
     *
     * @param id идентификатор заметки
     * @param link URL ссылки
     * @return обновленная заметка
     */
    @DeleteMapping("/notes/{id}/links")
    public ResponseEntity<ApiResponse<NoteDTO>> removeLink(
            @PathVariable Long id,
            @RequestBody String link) {

        Note note = noteService.removeLink(id, link);
        NoteDTO noteDTO = convertToDTO(note);

        return ResponseEntity.ok(
            ApiResponse.success("Ссылка удалена из заметки", noteDTO)
        );
    }

    /**
     * Установить расписание для заметки.
     *
     * @param id идентификатор заметки
     * @param scheduledAt время напоминания (ISO формат)
     * @return обновленная заметка
     */
    @PatchMapping("/notes/{id}/schedule")
    public ResponseEntity<ApiResponse<NoteDTO>> scheduleNote(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime scheduledAt) {

        Note note = noteService.scheduleNote(id, scheduledAt);
        NoteDTO noteDTO = convertToDTO(note);

        return ResponseEntity.ok(
            ApiResponse.success("Расписание заметки установлено", noteDTO)
        );
    }

    /**
     * Отменить расписание заметки.
     *
     * @param id идентификатор заметки
     * @return обновленная заметка
     */
    @DeleteMapping("/notes/{id}/schedule")
    public ResponseEntity<ApiResponse<NoteDTO>> cancelSchedule(@PathVariable Long id) {
        Note note = noteService.scheduleNote(id, null);
        NoteDTO noteDTO = convertToDTO(note);

        return ResponseEntity.ok(
            ApiResponse.success("Расписание заметки отменено", noteDTO)
        );
    }

    /**
     * Удалить заметку.
     *
     * @param id идентификатор заметки
     * @return результат удаления
     */
    @DeleteMapping("/notes/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteNote(@PathVariable Long id) {
        Note note = noteService.getNoteById(id);

        if (note == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Заметка с ID " + id + " не найдена"));
        }

        noteService.deleteNote(id);

        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.success("Заметка успешно удалена"));
    }

    /**
     * Поиск заметок по содержанию.
     *
     * @param query поисковый запрос
     * @return список найденных заметок
     */
    @GetMapping("/notes/search")
    public ResponseEntity<ApiResponse<List<NoteDTO>>> searchNotes(@RequestParam String query) {
        List<Note> notes = noteService.searchNotesByContent(query);

        List<NoteDTO> noteDTOs = notes.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(
            ApiResponse.success("Найдено " + noteDTOs.size() + " заметок", noteDTOs)
        );
    }

    /**
     * Получить запланированные заметки на дату.
     *
     * @param date дата в формате ISO
     * @return список запланированных заметок
     */
    @GetMapping("/notes/scheduled")
    public ResponseEntity<ApiResponse<List<NoteDTO>>> getScheduledNotes(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {

        List<Note> notes = noteService.getScheduledNotesForDate(date);

        List<NoteDTO> noteDTOs = notes.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(
            ApiResponse.success("Найдено " + noteDTOs.size() + " запланированных заметок", noteDTOs)
        );
    }

    /**
     * Получить просроченные заметки.
     *
     * @return список просроченных заметок
     */
    @GetMapping("/notes/overdue")
    public ResponseEntity<ApiResponse<List<NoteDTO>>> getOverdueNotes() {
        List<Note> notes = noteService.getOverdueScheduledNotes();

        List<NoteDTO> noteDTOs = notes.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(
            ApiResponse.success("Найдено " + noteDTOs.size() + " просроченных заметок", noteDTOs)
        );
    }

    /**
     * Получить статистику по заметкам.
     *
     * @return статистика системы
     */
    @GetMapping("/notes/statistics")
    public ResponseEntity<ApiResponse<StatisticsDTO>> getNoteStatistics() {
        long[] stats = noteService.getNoteStatistics();
        long[] overdueStats = noteService.getOverdueScheduledNotes().size() > 0 ?
                new long[]{noteService.getOverdueScheduledNotes().size()} : new long[]{0};

        StatisticsDTO statistics = new StatisticsDTO(
                0, // folders - будет добавлено позже
                0, // groups - будет добавлено позже
                stats[0], // totalNotes
                stats[1], // scheduledNotes
                stats[2], // notesWithAttachments
                stats[3], // notesWithLinks
                overdueStats[0] // overdueNotes
        );

        return ResponseEntity.ok(
            ApiResponse.success("Статистика успешно получена", statistics)
        );
    }

    /**
     * Преобразование сущности Note в DTO.
     */
    private NoteDTO convertToDTO(Note note) {
        NoteDTO dto = new NoteDTO();
        dto.setId(note.getId());
        dto.setGroupId(note.getGroup().getId());
        dto.setContent(note.getContent());
        dto.setAttachments(note.getAttachments());
        dto.setLinks(note.getLinks());
        dto.setCreatedAt(note.getCreatedAt());
        dto.setUpdatedAt(note.getUpdatedAt());
        dto.setScheduledAt(note.getScheduledAt());
        dto.setIsScheduled(note.getIsScheduled());

        return dto;
    }
}




