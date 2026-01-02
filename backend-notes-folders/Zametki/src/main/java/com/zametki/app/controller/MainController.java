package com.zametki.app.controller;

import com.zametki.app.database.DatabaseConnection;
import com.zametki.app.model.Folder;
import com.zametki.app.model.Group;
import com.zametki.app.model.Note;
import com.zametki.app.repository.FolderRepository;
import com.zametki.app.repository.GroupRepository;
import com.zametki.app.repository.NoteRepository;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Главный контроллер приложения
 */
public class MainController implements Initializable {

    private static final Logger logger = LoggerFactory.getLogger(MainController.class);

    // ===== FXML элементы =====
    @FXML
    private TreeView<String> folderTreeView;

    @FXML
    private VBox noteAreaVBox;

    @FXML
    private BorderPane mainBorderPane;

    @FXML
    private Label groupNameLabel;

    @FXML
    private TextArea noteTextArea;

    @FXML
    private Button sendButton;

    // ===== Repository поля =====
    private FolderRepository folderRepository;
    private GroupRepository groupRepository;
    private NoteRepository noteRepository;

    // ===== Текущая выбранная папка и группа =====
    private Folder currentFolder;
    private Group currentGroup;

    // ===== Хранилище для связи TreeItem с объектами =====
    private Map<TreeItem<String>, Folder> folderMap = new HashMap<>();
    private Map<TreeItem<String>, Group> groupMap = new HashMap<>();
    private List<Folder> allFolders;

    // ===== ИНИЦИАЛИЗАЦИЯ =====
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        try {
            logger.info("=== ИНИЦИАЛИЗАЦИЯ MAINCONTROLLER ===");

            // 1. Проверка FXML привязки
            logger.info("Проверка FXML элементов...");
            checkFxmlElements();

            // 2. Инициализация репозиториев (ПРАВИЛЬНЫЙ СПОСОБ)
            logger.info("Инициализация репозиториев...");
            initializeRepositories();

            // 3. Проверка, что репозитории не null
            if (folderRepository == null) {
                logger.error("folderRepository is NULL!");
                showAlert("Ошибка", "FolderRepository не инициализирован");
                return;
            }
            if (groupRepository == null) {
                logger.error("groupRepository is NULL!");
                showAlert("Ошибка", "GroupRepository не инициализирован");
                return;
            }
            if (noteRepository == null) {
                logger.error("noteRepository is NULL!");
                showAlert("Ошибка", "NoteRepository не инициализирован");
                return;
            }

            logger.info("Все репозитории инициализированы успешно");

            // 4. Загрузка данных
            loadFolders();

            logger.info("MainController инициализирован успешно");

        } catch (Exception e) {
            logger.error("Критическая ошибка инициализации", e);
            showAlert("Ошибка", "Не удалось инициализировать приложение: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void checkFxmlElements() {
        if (folderTreeView == null) logger.error("folderTreeView is NULL");
        else logger.info("folderTreeView: OK");

        if (noteAreaVBox == null) logger.error("noteAreaVBox is NULL");
        else logger.info("noteAreaVBox: OK");

        if (noteTextArea == null) logger.error("noteTextArea is NULL");
        else logger.info("noteTextArea: OK");

        if (sendButton == null) logger.error("sendButton is NULL");
        else logger.info("sendButton: OK");

        if (groupNameLabel == null) logger.error("groupNameLabel is NULL");
        else logger.info("groupNameLabel: OK");
    }

    private void initializeRepositories() {
        try {
            folderRepository = new FolderRepository();
            logger.info("FolderRepository создан: {}", folderRepository != null);

            groupRepository = new GroupRepository();
            logger.info("GroupRepository создан: {}", groupRepository != null);

            noteRepository = new NoteRepository();
            logger.info("NoteRepository создан: {}", noteRepository != null);

        } catch (Exception e) {
            logger.error("Ошибка создания репозиториев", e);
            throw new RuntimeException("Не удалось создать репозитории", e);
        }
    }

    @FXML
    private void onTestButton() {
        try {
            logger.info("=== ТЕСТИРОВАНИЕ ФУНКЦИОНАЛА ===");

            // 1. Тест создания папки
            logger.info("Тест создания папки...");
            Folder testFolder = folderRepository.createFolder("Тестовая папка", null);
            if (testFolder != null && testFolder.getId() != null) {
                logger.info("Папка создана успешно: ID {}", testFolder.getId());

                // 2. Тест создания группы
                logger.info("Тест создания группы...");
                Group testGroup = groupRepository.createGroup(testFolder.getId(), "Тестовая группа", "Описание");
                if (testGroup != null && testGroup.getId() != null) {
                    logger.info("Группа создана успешно: ID {}", testGroup.getId());

                    // 3. Тест создания заметки
                    logger.info("Тест создания заметки...");
                    Note testNote = new Note();
                    testNote.setGroupId(testGroup.getId());
                    testNote.setContent("Тестовая заметка " + System.currentTimeMillis());

                    Note createdNote = noteRepository.createNote(testNote);
                    if (createdNote != null && createdNote.getId() != null) {
                        logger.info("Заметка создана успешно: ID {}", createdNote.getId());
                        showAlert("Тест", "Все операции выполнены успешно!");
                    } else {
                        logger.error("Ошибка создания заметки");
                    }
                } else {
                    logger.error("Ошибка создания группы");
                }
            } else {
                logger.error("Ошибка создания папки");
            }

        } catch (Exception e) {
            logger.error("Ошибка тестирования", e);
            showAlert("Ошибка теста", e.getMessage());
        }
    }

    // ===== МЕТОДЫ ЛОГИКИ =====

    /**
     * Загрузить папки в TreeView из БД
     */
    private void loadFolders() {
        try {
            logger.info("Начало загрузки папок...");

            // Проверка, что репозиторий не null
            if (folderRepository == null) {
                logger.error("folderRepository is NULL в loadFolders()!");
                showAlert("Ошибка", "Репозиторий папок не доступен");
                return;
            }

            // Простая проверка работы репозитория
            logger.info("Вызов folderRepository.getAllFolders()...");
            List<Folder> folders = folderRepository.getAllFolders();
            logger.info("Получено папок: {}", folders != null ? folders.size() : "null");

            if (folders == null) {
                logger.error("folderRepository.getAllFolders() вернул null!");
                showAlert("Ошибка", "Не удалось получить папки из БД");
                return;
            }

            // Создаем простую структуру для теста
            TreeItem<String> rootItem = new TreeItem<>("📁 Папки");
            rootItem.setExpanded(true);

            for (Folder folder : folders) {
                TreeItem<String> folderItem = new TreeItem<>(folder.getName());
                rootItem.getChildren().add(folderItem);
                logger.info("Добавлена папка: {}", folder.getName());
            }

            // Если папок нет, добавим тестовую
            if (folders.isEmpty()) {
                TreeItem<String> testItem = new TreeItem<>("Тестовая папка");
                rootItem.getChildren().add(testItem);
                logger.info("Добавлена тестовая папка");
            }

            folderTreeView.setRoot(rootItem);
            logger.info("TreeView загружено успешно");

        } catch (Exception e) {
            logger.error("Ошибка в loadFolders()", e);
            showAlert("Ошибка", "loadFolders: " + e.getMessage());
        }
    }




    /**
     * Обработчик выбора элемента в дереве (папка или группа)
     */
    private void onTreeItemSelected(TreeItem<String> selectedItem) {
        // Проверяем если это папка
        if (folderMap.containsKey(selectedItem)) {
            currentFolder = folderMap.get(selectedItem);
            currentGroup = null;
            groupNameLabel.setText("📁 " + currentFolder.getName());
            noteAreaVBox.getChildren().clear();
            Label label = new Label("Выберите группу для просмотра заметок");
            label.setStyle("-fx-text-alignment: center; -fx-font-size: 14; -fx-text-fill: #999;");
            noteAreaVBox.getChildren().add(label);
        }
        // Проверяем если это группа
        else if (groupMap.containsKey(selectedItem)) {
            currentGroup = groupMap.get(selectedItem);
            currentFolder = null;
            onSelectGroup(currentGroup);
        }
    }

    /**
     * Обработчик выбора группы - показать заметки этой группы
     */
    private void onSelectGroup(Group group) {
        try {
            logger.info("Выбрана группа: " + group.getName());

            currentGroup = group;

            // Обновить заголовок
            groupNameLabel.setText("📝 " + group.getName());

            // Получить заметки для этой группы
            List<Note> notes = noteRepository.getNotesByGroupId(group.getId());
            logger.info("Найдено заметок: " + notes.size());

            // Очистить и заполнить область заметок
            noteAreaVBox.getChildren().clear();

            if (notes.isEmpty()) {
                Label emptyLabel = new Label("Нет заметок.\nСоздайте первую!");
                emptyLabel.setStyle("-fx-text-alignment: center; -fx-font-size: 14; -fx-text-fill: #999;");
                noteAreaVBox.getChildren().add(emptyLabel);
            } else {
                for (Note note : notes) {
                    VBox noteBox = createNoteBox(note);
                    noteAreaVBox.getChildren().add(noteBox);
                }
            }

        } catch (Exception e) {
            logger.error("Ошибка при выборе группы", e);
            e.printStackTrace();
        }
    }

    /**
     * Создать визуальный компонент для отображения одной заметки
     */
    private VBox createNoteBox(Note note) {
        VBox vBox = new VBox(5);
        vBox.setStyle("-fx-border-color: #ddd; -fx-border-radius: 5; -fx-padding: 10; -fx-background-color: #f9f9f9;");

        Label noteLabel = new Label(note.getContent());
        noteLabel.setWrapText(true);
        noteLabel.setStyle("-fx-font-size: 12;");

        String timeStr = note.getCreatedAt() != null ? note.getCreatedAt().toString() : "Неизвестно";
        Label timeLabel = new Label(timeStr);
        timeLabel.setStyle("-fx-font-size: 10; -fx-text-fill: #999;");

        vBox.getChildren().addAll(noteLabel, timeLabel);
        return vBox;
    }

    /**
     * Обработчик кнопки "Отправить" - сохранить новую заметку
     */
    @FXML
    private void onSendNote() {
        try {
            String content = noteTextArea.getText().trim();

            if (content.isEmpty()) {
                showAlert("Ошибка", "Введите текст заметки!");
                return;
            }

            if (currentGroup == null) {
                showAlert("Ошибка", "Выберите группу перед добавлением заметки!");
                return;
            }

            // Создать новую заметку
            Note note = new Note();
            note.setGroupId(currentGroup.getId());
            note.setContent(content);

            // Сохранить в БД
            Note savedNote = noteRepository.createNote(note);

            if (savedNote != null) {
                logger.info("Заметка сохранена для группы: " + currentGroup.getName());

                // Очистить поле ввода
                noteTextArea.clear();

                // Перезагрузить заметки
                onSelectGroup(currentGroup);
            } else {
                showAlert("Ошибка", "Не удалось сохранить заметку в БД");
            }

        } catch (Exception e) {
            logger.error("Ошибка при сохранении заметки", e);
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось сохранить заметку: " + e.getMessage());
        }
    }

    /**
     * Показать контекстное меню при правом клике
     */
    private void showContextMenu(TreeItem<String> selectedItem, javafx.scene.input.MouseEvent event) {
        ContextMenu contextMenu = new ContextMenu();

        if (folderMap.containsKey(selectedItem)) {
            // Меню для папки
            Folder folder = folderMap.get(selectedItem);

            MenuItem newGroupItem = new MenuItem("Новая группа");
            newGroupItem.setOnAction(e -> createNewGroup(folder, selectedItem));

            MenuItem renameItem = new MenuItem("Переименовать");
            renameItem.setOnAction(e -> renameFolder(folder, selectedItem));

            MenuItem deleteItem = new MenuItem("Удалить");
            deleteItem.setOnAction(e -> deleteFolder(folder, selectedItem));

            contextMenu.getItems().addAll(newGroupItem, new SeparatorMenuItem(), renameItem, deleteItem);
        }
        else if (groupMap.containsKey(selectedItem)) {
            // Меню для группы
            Group group = groupMap.get(selectedItem);

            MenuItem renameItem = new MenuItem("Переименовать");
            renameItem.setOnAction(e -> renameGroup(group, selectedItem));

            MenuItem deleteItem = new MenuItem("Удалить");
            deleteItem.setOnAction(e -> deleteGroup(group, selectedItem));

            contextMenu.getItems().addAll(renameItem, new SeparatorMenuItem(), deleteItem);
        }

        contextMenu.show(folderTreeView, event.getScreenX(), event.getScreenY());
    }

    /**
     * Создать новую группу в папке
     */
    private void createNewGroup(Folder folder, TreeItem<String> folderItem) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Новая группа");
        dialog.setHeaderText("Создать новую группу в папке: " + folder.getName());
        dialog.setContentText("Введите имя группы:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent() && !result.get().trim().isEmpty()) {
            String groupName = result.get().trim();

            // Создать группу в БД
            Group newGroup = groupRepository.createGroup(folder.getId(), groupName, null);

            if (newGroup != null) {
                logger.info("Создана новая группа: " + groupName);

                // Добавить в UI
                TreeItem<String> groupItem = new TreeItem<>(groupName);
                groupMap.put(groupItem, newGroup);
                folderItem.getChildren().add(groupItem);
                folderItem.setExpanded(true);

                showAlert("Успех", "Группа '" + groupName + "' создана!");
            } else {
                showAlert("Ошибка", "Не удалось создать группу");
            }
        }
    }

    /**
     * Переименовать группу
     */
    private void renameGroup(Group group, TreeItem<String> groupItem) {
        TextInputDialog dialog = new TextInputDialog(group.getName());
        dialog.setTitle("Переименовать группу");
        dialog.setHeaderText("Введите новое имя группы");
        dialog.setContentText("Имя:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent() && !result.get().trim().isEmpty()) {
            String newName = result.get().trim();

            // Обновить в БД
            group.setName(newName);
            groupRepository.updateGroup(group);

            logger.info("Группа переименована на: " + newName);

            // Обновить в UI
            groupItem.setValue(newName);
            if (currentGroup != null && currentGroup.getId() == group.getId()) {
                groupNameLabel.setText("📝 " + newName);
            }

            showAlert("Успех", "Группа переименована!");
        }
    }

    /**
     * Удалить группу
     */
    private void deleteGroup(Group group, TreeItem<String> groupItem) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Удалить группу");
        confirmation.setHeaderText("Вы уверены?");
        confirmation.setContentText("Удалить группу '" + group.getName() + "'? Все заметки в группе будут удалены!");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            groupRepository.deleteGroup(group.getId());
            logger.info("Группа удалена: " + group.getName());

            // Удалить из UI и из карты
            groupItem.getParent().getChildren().remove(groupItem);
            groupMap.remove(groupItem);

            if (currentGroup != null && currentGroup.getId() == group.getId()) {
                currentGroup = null;
                noteAreaVBox.getChildren().clear();
            }

            showAlert("Успех", "Группа удалена!");
        }
    }

    /**
     * Переименовать папку
     */
    private void renameFolder(Folder folder, TreeItem<String> folderItem) {
        TextInputDialog dialog = new TextInputDialog(folder.getName());
        dialog.setTitle("Переименовать папку");
        dialog.setHeaderText("Введите новое имя папки");
        dialog.setContentText("Имя:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent() && !result.get().trim().isEmpty()) {
            String newName = result.get().trim();

            // Обновить в БД
            folder.setName(newName);
            folderRepository.updateFolder(folder);

            logger.info("Папка переименована на: " + newName);

            // Обновить в UI
            folderItem.setValue(newName);
            if (currentFolder != null && currentFolder.getId() == folder.getId()) {
                groupNameLabel.setText("📁 " + newName);
            }

            showAlert("Успех", "Папка переименована!");
        }
    }

    /**
     * Удалить папку
     */
    private void deleteFolder(Folder folder, TreeItem<String> folderItem) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Удалить папку");
        confirmation.setHeaderText("Вы уверены?");
        confirmation.setContentText("Удалить папку '" + folder.getName() + "'? Все группы и заметки будут удалены!");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            folderRepository.deleteFolder(folder.getId());
            logger.info("Папка удалена: " + folder.getName());

            // Удалить из UI и из карты
            folderItem.getParent().getChildren().remove(folderItem);
            folderMap.remove(folderItem);

            // Удалить все группы этой папки из карты
            for (TreeItem<String> child : folderItem.getChildren()) {
                groupMap.remove(child);
            }

            if (currentFolder != null && currentFolder.getId() == folder.getId()) {
                currentFolder = null;
                noteAreaVBox.getChildren().clear();
            }

            showAlert("Успех", "Папка удалена!");
        }
    }

    /**
     * Показать диалог с сообщением об ошибке
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
