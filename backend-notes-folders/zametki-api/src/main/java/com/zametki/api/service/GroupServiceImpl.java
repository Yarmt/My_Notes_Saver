package com.zametki.api.service;

import com.zametki.api.model.Folder;
import com.zametki.api.model.Group;
import com.zametki.api.repository.FolderRepository;
import com.zametki.api.repository.GroupRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Реализация сервиса для работы с группами.
 */
@Service
@Transactional
public class GroupServiceImpl implements GroupService {

    private static final Logger logger = LoggerFactory.getLogger(GroupServiceImpl.class);

    private final GroupRepository groupRepository;
    private final FolderRepository folderRepository;

    @Autowired
    public GroupServiceImpl(GroupRepository groupRepository, FolderRepository folderRepository) {
        this.groupRepository = groupRepository;
        this.folderRepository = folderRepository;
    }

    @Override
    @Transactional
    public Group createGroup(Long folderId, String name, String description) {
        logger.info("Создание новой группы: folderId={}, name={}, description={}",
                   folderId, name, description);

        // Валидация входных данных
        if (folderId == null) {
            throw new IllegalArgumentException("ID папки не может быть null");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название группы не может быть пустым");
        }

        String trimmedName = name.trim();

        try {
            // Проверить существование папки
            Folder folder = folderRepository.findById(folderId)
                    .orElseThrow(() -> new RuntimeException("Папка с ID " + folderId + " не найдена"));

            // Проверить уникальность имени группы в папке
            if (groupRepository.existsByNameAndFolderId(trimmedName, folderId)) {
                throw new IllegalArgumentException(
                    "Группа с названием '" + trimmedName + "' уже существует в этой папке");
            }

            // Создание новой группы
            Group group = new Group(trimmedName, description, folder);
            Group savedGroup = groupRepository.save(group);

            logger.info("Группа создана успешно: id={}, name={}, folderId={}",
                       savedGroup.getId(), savedGroup.getName(), folderId);
            return savedGroup;

        } catch (IllegalArgumentException e) {
            // Пробрасываем бизнес-исключения без обертывания
            throw e;
        } catch (Exception e) {
            logger.error("Ошибка при создании группы: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось создать группу: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Group> getGroupsByFolderId(Long folderId) {
        logger.debug("Получение групп папки: folderId={}", folderId);

        if (folderId == null) {
            throw new IllegalArgumentException("ID папки не может быть null");
        }

        try {
            List<Group> groups = groupRepository.findByFolderIdOrderByUpdatedAtDesc(folderId);
            logger.debug("Найдено {} групп в папке {}", groups.size(), folderId);
            return groups;

        } catch (Exception e) {
            logger.error("Ошибка при получении групп папки {}: {}", folderId, e.getMessage(), e);
            throw new RuntimeException("Не удалось получить группы папки: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Group getGroupById(Long id) {
        logger.debug("Поиск группы по ID: {}", id);

        if (id == null) {
            throw new IllegalArgumentException("ID группы не может быть null");
        }

        return groupRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public Group renameGroup(Long groupId, String newName) {
        logger.info("Переименование группы: id={}, newName={}", groupId, newName);

        // Валидация входных данных
        if (groupId == null) {
            throw new IllegalArgumentException("ID группы не может быть null");
        }

        if (newName == null || newName.trim().isEmpty()) {
            throw new IllegalArgumentException("Новое название группы не может быть пустым");
        }

        String trimmedNewName = newName.trim();

        try {
            // Найти группу
            Group group = groupRepository.findById(groupId)
                    .orElseThrow(() -> new RuntimeException("Группа с ID " + groupId + " не найдена"));

            // Проверить, что новое имя отличается от текущего
            if (group.getName().equals(trimmedNewName)) {
                logger.info("Новое имя совпадает с текущим, изменений не требуется");
                return group;
            }

            // Проверить уникальность нового имени в папке
            Long folderId = group.getFolder().getId();
            if (groupRepository.existsByNameAndFolderId(trimmedNewName, folderId)) {
                throw new IllegalArgumentException(
                    "Группа с названием '" + trimmedNewName + "' уже существует в этой папке");
            }

            // Обновить название
            group.setName(trimmedNewName);
            Group savedGroup = groupRepository.save(group);

            logger.info("Группа переименована успешно: id={}, oldName={}, newName={}",
                       groupId, group.getName(), savedGroup.getName());
            return savedGroup;

        } catch (IllegalArgumentException e) {
            // Пробрасываем бизнес-исключения без обертывания
            throw e;
        } catch (Exception e) {
            logger.error("Ошибка при переименовании группы {}: {}", groupId, e.getMessage(), e);
            throw new RuntimeException("Не удалось переименовать группу: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public Group updateGroupDescription(Long groupId, String description) {
        logger.info("Обновление описания группы: id={}, description={}", groupId, description);

        if (groupId == null) {
            throw new IllegalArgumentException("ID группы не может быть null");
        }

        try {
            // Найти группу
            Group group = groupRepository.findById(groupId)
                    .orElseThrow(() -> new RuntimeException("Группа с ID " + groupId + " не найдена"));

            // Обновить описание
            group.setDescription(description);
            Group savedGroup = groupRepository.save(group);

            logger.info("Описание группы обновлено успешно: id={}", groupId);
            return savedGroup;

        } catch (RuntimeException e) {
            // Пробрасываем бизнес-исключения без обертывания
            throw e;
        } catch (Exception e) {
            logger.error("Ошибка при обновлении описания группы {}: {}", groupId, e.getMessage(), e);
            throw new RuntimeException("Не удалось обновить описание группы: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public void deleteGroup(Long groupId) {
        logger.info("Удаление группы: id={}", groupId);

        if (groupId == null) {
            throw new IllegalArgumentException("ID группы не может быть null");
        }

        try {
            // Проверить существование группы
            Group group = groupRepository.findById(groupId)
                    .orElseThrow(() -> new RuntimeException("Группа с ID " + groupId + " не найдена"));

            // Получить статистику перед удалением для логирования
            long noteCount = groupRepository.countNotesByGroupId(groupId);

            // Каскадное удаление выполнится автоматически через JPA
            groupRepository.deleteById(groupId);

            logger.info("Группа удалена успешно: id={}, name={}, notes={}",
                       groupId, group.getName(), noteCount);

        } catch (RuntimeException e) {
            // Пробрасываем бизнес-исключения без обертывания
            throw e;
        } catch (Exception e) {
            logger.error("Ошибка при удалении группы {}: {}", groupId, e.getMessage(), e);
            throw new RuntimeException("Не удалось удалить группу: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByNameAndFolderId(String name, Long folderId) {
        if (name == null || name.trim().isEmpty() || folderId == null) {
            return false;
        }

        return groupRepository.existsByNameAndFolderId(name.trim(), folderId);
    }

    @Override
    @Transactional(readOnly = true)
    public long getNoteCountByGroupId(Long groupId) {
        if (groupId == null) {
            throw new IllegalArgumentException("ID группы не может быть null");
        }

        try {
            return groupRepository.countNotesByGroupId(groupId);
        } catch (Exception e) {
            logger.error("Ошибка при получении количества заметок группы {}: {}", groupId, e.getMessage(), e);
            throw new RuntimeException("Не удалось получить количество заметок группы: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Group> findGroupsWithoutNotes() {
        logger.debug("Поиск групп без заметок");

        try {
            List<Group> emptyGroups = groupRepository.findGroupsWithoutNotes();
            logger.debug("Найдено {} пустых групп", emptyGroups.size());
            return emptyGroups;

        } catch (Exception e) {
            logger.error("Ошибка при поиске пустых групп: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось найти пустые группы: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public Group moveGroupToFolder(Long groupId, Long newFolderId) {
        logger.info("Перемещение группы в другую папку: groupId={}, newFolderId={}", groupId, newFolderId);

        // Валидация входных данных
        if (groupId == null) {
            throw new IllegalArgumentException("ID группы не может быть null");
        }

        if (newFolderId == null) {
            throw new IllegalArgumentException("ID новой папки не может быть null");
        }

        try {
            // Найти группу
            Group group = groupRepository.findById(groupId)
                    .orElseThrow(() -> new RuntimeException("Группа с ID " + groupId + " не найдена"));

            // Найти новую папку
            Folder newFolder = folderRepository.findById(newFolderId)
                    .orElseThrow(() -> new RuntimeException("Папка с ID " + newFolderId + " не найдена"));

            // Проверить, что перемещение необходимо
            if (group.getFolder().getId().equals(newFolderId)) {
                logger.info("Группа уже находится в указанной папке");
                return group;
            }

            // Проверить уникальность имени группы в новой папке
            if (groupRepository.existsByNameAndFolderId(group.getName(), newFolderId)) {
                throw new IllegalArgumentException(
                    "Группа с названием '" + group.getName() + "' уже существует в целевой папке");
            }

            // Переместить группу
            group.setFolder(newFolder);
            Group savedGroup = groupRepository.save(group);

            logger.info("Группа перемещена успешно: id={}, name={}, oldFolderId={}, newFolderId={}",
                       groupId, savedGroup.getName(), group.getFolder().getId(), newFolderId);
            return savedGroup;

        } catch (IllegalArgumentException e) {
            // Пробрасываем бизнес-исключения без обертывания
            throw e;
        } catch (Exception e) {
            logger.error("Ошибка при перемещении группы {} в папку {}: {}",
                        groupId, newFolderId, e.getMessage(), e);
            throw new RuntimeException("Не удалось переместить группу: " + e.getMessage(), e);
        }
    }
}




