package com.zametki.api.service;

import com.zametki.api.model.Folder;
import com.zametki.api.repository.FolderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Реализация сервиса для работы с папками.
 */
@Service
@Transactional
public class FolderServiceImpl implements FolderService {

    private static final Logger logger = LoggerFactory.getLogger(FolderServiceImpl.class);

    private final FolderRepository folderRepository;

    @Autowired
    public FolderServiceImpl(FolderRepository folderRepository) {
        this.folderRepository = folderRepository;
    }

    @Override
    @Transactional
    public Folder createFolder(String name, String iconPath) {
        logger.info("Создание новой папки: name={}, iconPath={}", name, iconPath);

        // Валидация входных данных
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название папки не может быть пустым");
        }

        String trimmedName = name.trim();

        // Проверка уникальности имени
        if (folderRepository.existsByName(trimmedName)) {
            throw new IllegalArgumentException("Папка с названием '" + trimmedName + "' уже существует");
        }

        try {
            // Создание новой папки
            Folder folder = new Folder(trimmedName, iconPath);
            Folder savedFolder = folderRepository.save(folder);

            logger.info("Папка создана успешно: id={}, name={}", savedFolder.getId(), savedFolder.getName());
            return savedFolder;

        } catch (Exception e) {
            logger.error("Ошибка при создании папки: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось создать папку: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Folder> getAllFolders() {
        logger.debug("Получение списка всех папок");

        try {
            List<Folder> folders = folderRepository.findAllOrderByUpdatedAtDesc();
            logger.debug("Найдено {} папок", folders.size());
            return folders;

        } catch (Exception e) {
            logger.error("Ошибка при получении списка папок: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось получить список папок: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Folder getFolderById(Long id) {
        logger.debug("Поиск папки по ID: {}", id);

        if (id == null) {
            throw new IllegalArgumentException("ID папки не может быть null");
        }

        return folderRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public Folder renameFolder(Long folderId, String newName) {
        logger.info("Переименование папки: id={}, newName={}", folderId, newName);

        // Валидация входных данных
        if (folderId == null) {
            throw new IllegalArgumentException("ID папки не может быть null");
        }

        if (newName == null || newName.trim().isEmpty()) {
            throw new IllegalArgumentException("Новое название папки не может быть пустым");
        }

        String trimmedNewName = newName.trim();

        try {
            // Найти папку
            Folder folder = folderRepository.findById(folderId)
                    .orElseThrow(() -> new RuntimeException("Папка с ID " + folderId + " не найдена"));

            // Проверить, что новое имя отличается от текущего
            if (folder.getName().equals(trimmedNewName)) {
                logger.info("Новое имя совпадает с текущим, изменений не требуется");
                return folder;
            }

            // Проверить уникальность нового имени
            if (folderRepository.existsByName(trimmedNewName)) {
                throw new IllegalArgumentException("Папка с названием '" + trimmedNewName + "' уже существует");
            }

            // Обновить название
            folder.setName(trimmedNewName);
            Folder savedFolder = folderRepository.save(folder);

            logger.info("Папка переименована успешно: id={}, oldName={}, newName={}",
                       folderId, folder.getName(), savedFolder.getName());
            return savedFolder;

        } catch (IllegalArgumentException e) {
            // Пробрасываем бизнес-исключения без обертывания
            throw e;
        } catch (Exception e) {
            logger.error("Ошибка при переименовании папки {}: {}", folderId, e.getMessage(), e);
            throw new RuntimeException("Не удалось переименовать папку: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public void deleteFolder(Long folderId) {
        logger.info("Удаление папки: id={}", folderId);

        if (folderId == null) {
            throw new IllegalArgumentException("ID папки не может быть null");
        }

        try {
            // Проверить существование папки
            Folder folder = folderRepository.findById(folderId)
                    .orElseThrow(() -> new RuntimeException("Папка с ID " + folderId + " не найдена"));

            // Получить статистику перед удалением для логирования
            long[] stats = getFolderStatistics(folderId);

            // Каскадное удаление выполнится автоматически через JPA
            folderRepository.deleteById(folderId);

            logger.info("Папка удалена успешно: id={}, name={}, groups={}, notes={}",
                       folderId, folder.getName(), stats[0], stats[1]);

        } catch (RuntimeException e) {
            // Пробрасываем бизнес-исключения без обертывания
            throw e;
        } catch (Exception e) {
            logger.error("Ошибка при удалении папки {}: {}", folderId, e.getMessage(), e);
            throw new RuntimeException("Не удалось удалить папку: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }

        return folderRepository.existsByName(name.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public long[] getFolderStatistics(Long folderId) {
        if (folderId == null) {
            throw new IllegalArgumentException("ID папки не может быть null");
        }

        try {
            long groupsCount = folderRepository.countGroupsByFolderId(folderId);
            long notesCount = folderRepository.countNotesByFolderId(folderId);

            return new long[]{groupsCount, notesCount};

        } catch (Exception e) {
            logger.error("Ошибка при получении статистики папки {}: {}", folderId, e.getMessage(), e);
            throw new RuntimeException("Не удалось получить статистику папки: " + e.getMessage(), e);
        }
    }
}




