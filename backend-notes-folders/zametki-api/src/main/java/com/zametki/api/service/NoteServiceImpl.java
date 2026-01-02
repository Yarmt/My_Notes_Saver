package com.zametki.api.service;

import com.zametki.api.model.Group;
import com.zametki.api.model.Note;
import com.zametki.api.repository.GroupRepository;
import com.zametki.api.repository.NoteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Реализация сервиса для работы с заметками.
 * Содержит основную бизнес-логику операций с заметками.
 */
@Service
@Transactional
public class NoteServiceImpl implements NoteService {

    private static final Logger logger = LoggerFactory.getLogger(NoteServiceImpl.class);

    private final NoteRepository noteRepository;
    private final GroupRepository groupRepository;

    @Autowired
    public NoteServiceImpl(NoteRepository noteRepository, GroupRepository groupRepository) {
        this.noteRepository = noteRepository;
        this.groupRepository = groupRepository;
    }

    @Override
    @Transactional
    public Note createNote(Long groupId, String content, List<String> attachments, List<String> links, LocalDateTime scheduledAt) {
        logger.info("Создание новой заметки: groupId={}, contentLength={}, attachmentsCount={}, linksCount={}, scheduledAt={}",
                   groupId, content != null ? content.length() : 0,
                   attachments != null ? attachments.size() : 0,
                   links != null ? links.size() : 0, scheduledAt);

        // Валидация входных данных (аналог onSendNote из старого контроллера)
        if (groupId == null) {
            throw new IllegalArgumentException("ID группы не может быть null");
        }

        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Содержание заметки не может быть пустым");
        }

        String trimmedContent = content.trim();

        try {
            // Проверить существование группы (аналог проверки currentGroup != null)
            Group group = groupRepository.findById(groupId)
                    .orElseThrow(() -> new RuntimeException("Группа с ID " + groupId + " не найдена"));

            // Подготовить списки вложений и ссылок
            List<String> safeAttachments = (attachments != null) ? new ArrayList<>(attachments) : new ArrayList<>();
            List<String> safeLinks = (links != null) ? new ArrayList<>(links) : new ArrayList<>();

            // Удалить пустые элементы из списков
            safeAttachments.removeIf(item -> item == null || item.trim().isEmpty());
            safeLinks.removeIf(item -> item == null || item.trim().isEmpty());

            // Создание заметки
            Note note = new Note(trimmedContent, group, safeAttachments, safeLinks);

            // Установка расписания, если указано
            if (scheduledAt != null) {
                note.setScheduledAt(scheduledAt);
            }

            // Сохранение в БД
            Note savedNote = noteRepository.save(note);

            logger.info("Заметка создана успешно: id={}, groupId={}, contentLength={}",
                       savedNote.getId(), groupId, savedNote.getContent().length());

            return savedNote;

        } catch (IllegalArgumentException e) {
            // Пробрасываем бизнес-исключения без обертывания
            throw e;
        } catch (Exception e) {
            logger.error("Ошибка при создании заметки в группе {}: {}", groupId, e.getMessage(), e);
            throw new RuntimeException("Не удалось создать заметку: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Note> getNotesByGroupId(Long groupId) {
        logger.debug("Получение заметок группы: groupId={}", groupId);

        if (groupId == null) {
            throw new IllegalArgumentException("ID группы не может быть null");
        }

        try {
            List<Note> notes = noteRepository.findByGroupIdOrderByCreatedAtDesc(groupId);
            logger.debug("Найдено {} заметок в группе {}", notes.size(), groupId);
            return notes;

        } catch (Exception e) {
            logger.error("Ошибка при получении заметок группы {}: {}", groupId, e.getMessage(), e);
            throw new RuntimeException("Не удалось получить заметки группы: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Note getNoteById(Long id) {
        logger.debug("Поиск заметки по ID: {}", id);

        if (id == null) {
            throw new IllegalArgumentException("ID заметки не может быть null");
        }

        return noteRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public Note updateNoteContent(Long noteId, String content) {
        logger.info("Обновление содержания заметки: id={}, contentLength={}", noteId, content != null ? content.length() : 0);

        // Валидация входных данных
        if (noteId == null) {
            throw new IllegalArgumentException("ID заметки не может быть null");
        }

        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Содержание заметки не может быть пустым");
        }

        try {
            // Найти заметку
            Note note = noteRepository.findById(noteId)
                    .orElseThrow(() -> new RuntimeException("Заметка с ID " + noteId + " не найдена"));

            // Обновить содержание
            note.setContent(content.trim());
            Note savedNote = noteRepository.save(note);

            logger.info("Содержание заметки обновлено успешно: id={}", noteId);
            return savedNote;

        } catch (IllegalArgumentException e) {
            // Пробрасываем бизнес-исключения без обертывания
            throw e;
        } catch (Exception e) {
            logger.error("Ошибка при обновлении содержания заметки {}: {}", noteId, e.getMessage(), e);
            throw new RuntimeException("Не удалось обновить содержание заметки: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public Note updateNoteAttachments(Long noteId, List<String> attachments) {
        logger.info("Обновление вложений заметки: id={}, attachmentsCount={}", noteId, attachments != null ? attachments.size() : 0);

        if (noteId == null) {
            throw new IllegalArgumentException("ID заметки не может быть null");
        }

        try {
            // Найти заметку
            Note note = noteRepository.findById(noteId)
                    .orElseThrow(() -> new RuntimeException("Заметка с ID " + noteId + " не найдена"));

            // Очистить пустые элементы
            List<String> safeAttachments = (attachments != null) ? new ArrayList<>(attachments) : new ArrayList<>();
            safeAttachments.removeIf(item -> item == null || item.trim().isEmpty());

            // Обновить вложения
            note.setAttachments(safeAttachments);
            Note savedNote = noteRepository.save(note);

            logger.info("Вложения заметки обновлены успешно: id={}", noteId);
            return savedNote;

        } catch (RuntimeException e) {
            // Пробрасываем бизнес-исключения без обертывания
            throw e;
        } catch (Exception e) {
            logger.error("Ошибка при обновлении вложений заметки {}: {}", noteId, e.getMessage(), e);
            throw new RuntimeException("Не удалось обновить вложения заметки: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public Note updateNoteLinks(Long noteId, List<String> links) {
        logger.info("Обновление ссылок заметки: id={}, linksCount={}", noteId, links != null ? links.size() : 0);

        if (noteId == null) {
            throw new IllegalArgumentException("ID заметки не может быть null");
        }

        try {
            // Найти заметку
            Note note = noteRepository.findById(noteId)
                    .orElseThrow(() -> new RuntimeException("Заметка с ID " + noteId + " не найдена"));

            // Очистить пустые элементы
            List<String> safeLinks = (links != null) ? new ArrayList<>(links) : new ArrayList<>();
            safeLinks.removeIf(item -> item == null || item.trim().isEmpty());

            // Обновить ссылки
            note.setLinks(safeLinks);
            Note savedNote = noteRepository.save(note);

            logger.info("Ссылки заметки обновлены успешно: id={}", noteId);
            return savedNote;

        } catch (RuntimeException e) {
            // Пробрасываем бизнес-исключения без обертывания
            throw e;
        } catch (Exception e) {
            logger.error("Ошибка при обновлении ссылок заметки {}: {}", noteId, e.getMessage(), e);
            throw new RuntimeException("Не удалось обновить ссылки заметки: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public Note addAttachment(Long noteId, String attachment) {
        logger.info("Добавление вложения к заметке: id={}, attachment={}", noteId, attachment);

        if (noteId == null) {
            throw new IllegalArgumentException("ID заметки не может быть null");
        }

        if (attachment == null || attachment.trim().isEmpty()) {
            throw new IllegalArgumentException("Путь к вложению не может быть пустым");
        }

        try {
            // Найти заметку
            Note note = noteRepository.findById(noteId)
                    .orElseThrow(() -> new RuntimeException("Заметка с ID " + noteId + " не найдена"));

            // Добавить вложение
            note.addAttachment(attachment.trim());
            Note savedNote = noteRepository.save(note);

            logger.info("Вложение добавлено к заметке успешно: id={}", noteId);
            return savedNote;

        } catch (IllegalArgumentException e) {
            // Пробрасываем бизнес-исключения без обертывания
            throw e;
        } catch (Exception e) {
            logger.error("Ошибка при добавлении вложения к заметке {}: {}", noteId, e.getMessage(), e);
            throw new RuntimeException("Не удалось добавить вложение: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public Note removeAttachment(Long noteId, String attachment) {
        logger.info("Удаление вложения из заметки: id={}, attachment={}", noteId, attachment);

        if (noteId == null) {
            throw new IllegalArgumentException("ID заметки не может быть null");
        }

        if (attachment == null || attachment.trim().isEmpty()) {
            throw new IllegalArgumentException("Путь к вложению не может быть пустым");
        }

        try {
            // Найти заметку
            Note note = noteRepository.findById(noteId)
                    .orElseThrow(() -> new RuntimeException("Заметка с ID " + noteId + " не найдена"));

            // Удалить вложение
            note.removeAttachment(attachment.trim());
            Note savedNote = noteRepository.save(note);

            logger.info("Вложение удалено из заметки успешно: id={}", noteId);
            return savedNote;

        } catch (RuntimeException e) {
            // Пробрасываем бизнес-исключения без обертывания
            throw e;
        } catch (Exception e) {
            logger.error("Ошибка при удалении вложения из заметки {}: {}", noteId, e.getMessage(), e);
            throw new RuntimeException("Не удалось удалить вложение: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public Note addLink(Long noteId, String link) {
        logger.info("Добавление ссылки к заметке: id={}, link={}", noteId, link);

        if (noteId == null) {
            throw new IllegalArgumentException("ID заметки не может быть null");
        }

        if (link == null || link.trim().isEmpty()) {
            throw new IllegalArgumentException("URL ссылки не может быть пустым");
        }

        try {
            // Найти заметку
            Note note = noteRepository.findById(noteId)
                    .orElseThrow(() -> new RuntimeException("Заметка с ID " + noteId + " не найдена"));

            // Добавить ссылку
            note.addLink(link.trim());
            Note savedNote = noteRepository.save(note);

            logger.info("Ссылка добавлена к заметке успешно: id={}", noteId);
            return savedNote;

        } catch (IllegalArgumentException e) {
            // Пробрасываем бизнес-исключения без обертывания
            throw e;
        } catch (Exception e) {
            logger.error("Ошибка при добавлении ссылки к заметке {}: {}", noteId, e.getMessage(), e);
            throw new RuntimeException("Не удалось добавить ссылку: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public Note removeLink(Long noteId, String link) {
        logger.info("Удаление ссылки из заметки: id={}, link={}", noteId, link);

        if (noteId == null) {
            throw new IllegalArgumentException("ID заметки не может быть null");
        }

        if (link == null || link.trim().isEmpty()) {
            throw new IllegalArgumentException("URL ссылки не может быть пустым");
        }

        try {
            // Найти заметку
            Note note = noteRepository.findById(noteId)
                    .orElseThrow(() -> new RuntimeException("Заметка с ID " + noteId + " не найдена"));

            // Удалить ссылку
            note.removeLink(link.trim());
            Note savedNote = noteRepository.save(note);

            logger.info("Ссылка удалена из заметки успешно: id={}", noteId);
            return savedNote;

        } catch (RuntimeException e) {
            // Пробрасываем бизнес-исключения без обертывания
            throw e;
        } catch (Exception e) {
            logger.error("Ошибка при удалении ссылки из заметки {}: {}", noteId, e.getMessage(), e);
            throw new RuntimeException("Не удалось удалить ссылку: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public Note scheduleNote(Long noteId, LocalDateTime scheduledAt) {
        logger.info("Установка расписания для заметки: id={}, scheduledAt={}", noteId, scheduledAt);

        if (noteId == null) {
            throw new IllegalArgumentException("ID заметки не может быть null");
        }

        try {
            // Найти заметку
            Note note = noteRepository.findById(noteId)
                    .orElseThrow(() -> new RuntimeException("Заметка с ID " + noteId + " не найдена"));

            // Установить расписание
            note.setScheduledAt(scheduledAt);
            Note savedNote = noteRepository.save(note);

            logger.info("Расписание заметки установлено успешно: id={}, scheduledAt={}", noteId, scheduledAt);
            return savedNote;

        } catch (RuntimeException e) {
            // Пробрасываем бизнес-исключения без обертывания
            throw e;
        } catch (Exception e) {
            logger.error("Ошибка при установке расписания заметки {}: {}", noteId, e.getMessage(), e);
            throw new RuntimeException("Не удалось установить расписание: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public void deleteNote(Long noteId) {
        logger.info("Удаление заметки: id={}", noteId);

        if (noteId == null) {
            throw new IllegalArgumentException("ID заметки не может быть null");
        }

        try {
            // Проверить существование заметки
            Note note = noteRepository.findById(noteId)
                    .orElseThrow(() -> new RuntimeException("Заметка с ID " + noteId + " не найдена"));

            // Удалить заметку
            noteRepository.deleteById(noteId);

            logger.info("Заметка удалена успешно: id={}, contentLength={}",
                       noteId, note.getContent().length());

        } catch (RuntimeException e) {
            // Пробрасываем бизнес-исключения без обертывания
            throw e;
        } catch (Exception e) {
            logger.error("Ошибка при удалении заметки {}: {}", noteId, e.getMessage(), e);
            throw new RuntimeException("Не удалось удалить заметку: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public void deleteNotesByGroupId(Long groupId) {
        logger.info("Удаление всех заметок группы: groupId={}", groupId);

        if (groupId == null) {
            throw new IllegalArgumentException("ID группы не может быть null");
        }

        try {
            // Получить количество заметок перед удалением для логирования
            long noteCount = noteRepository.countByGroupId(groupId);

            // Удалить все заметки группы
            noteRepository.deleteByGroupId(groupId);

            logger.info("Все заметки группы удалены успешно: groupId={}, deletedCount={}", groupId, noteCount);

        } catch (Exception e) {
            logger.error("Ошибка при удалении заметок группы {}: {}", groupId, e.getMessage(), e);
            throw new RuntimeException("Не удалось удалить заметки группы: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Note> searchNotesByContent(String contentPart) {
        logger.debug("Поиск заметок по содержанию: contentPart={}", contentPart);

        if (contentPart == null || contentPart.trim().isEmpty()) {
            throw new IllegalArgumentException("Текст для поиска не может быть пустым");
        }

        try {
            List<Note> foundNotes = noteRepository.findByContentContainingIgnoreCase(contentPart.trim());
            logger.debug("Найдено {} заметок по запросу '{}'", foundNotes.size(), contentPart);
            return foundNotes;

        } catch (Exception e) {
            logger.error("Ошибка при поиске заметок по содержанию '{}': {}", contentPart, e.getMessage(), e);
            throw new RuntimeException("Не удалось выполнить поиск: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Note> getScheduledNotesForDate(LocalDateTime date) {
        logger.debug("Получение запланированных заметок на дату: {}", date);

        if (date == null) {
            throw new IllegalArgumentException("Дата не может быть null");
        }

        try {
            List<Note> scheduledNotes = noteRepository.findScheduledNotesForDate(date);
            logger.debug("Найдено {} запланированных заметок на {}", scheduledNotes.size(), date.toLocalDate());
            return scheduledNotes;

        } catch (Exception e) {
            logger.error("Ошибка при получении запланированных заметок на {}: {}", date, e.getMessage(), e);
            throw new RuntimeException("Не удалось получить запланированные заметки: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Note> getOverdueScheduledNotes() {
        logger.debug("Получение просроченных заметок");

        try {
            List<Note> overdueNotes = noteRepository.findOverdueScheduledNotes(LocalDateTime.now());
            logger.debug("Найдено {} просроченных заметок", overdueNotes.size());
            return overdueNotes;

        } catch (Exception e) {
            logger.error("Ошибка при получении просроченных заметок: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось получить просроченные заметки: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public long[] getNoteStatistics() {
        logger.debug("Получение статистики по заметкам");

        try {
            Object[] stats = noteRepository.getNoteStatistics();
            long[] result = new long[4];
            result[0] = (Long) stats[0]; // всего заметок
            result[1] = (Long) stats[1]; // запланированных
            result[2] = (Long) stats[2]; // с вложениями
            result[3] = (Long) stats[3]; // со ссылками

            logger.debug("Статистика заметок: всего={}, запланированных={}, с вложениями={}, со ссылками={}",
                        result[0], result[1], result[2], result[3]);
            return result;

        } catch (Exception e) {
            logger.error("Ошибка при получении статистики заметок: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось получить статистику заметок: " + e.getMessage(), e);
        }
    }
}




