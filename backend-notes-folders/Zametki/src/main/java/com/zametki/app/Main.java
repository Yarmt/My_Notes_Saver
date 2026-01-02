package com.zametki.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Главный класс приложения Zametki
 */
public class Main extends Application {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    @Override
    public void start(Stage primaryStage) throws IOException {
        logger.info("Запуск приложения Zametki");

        try {
            // Загрузить FXML
            FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("/fxml/main-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 1200, 800);

            // Применить стили
            String css = Main.class.getResource("/styles/styles.css").toExternalForm();
            scene.getStylesheets().add(css);

            // Установить окно
            primaryStage.setTitle("Zametki - Personal Notes");
            primaryStage.setScene(scene);
            primaryStage.show();

            logger.info("Окно приложения открыто");

        } catch (IOException e) {
            logger.error("Ошибка при загрузке UI", e);
            throw e;
        }
    }

    @Override
    public void stop() {
        logger.info("Завершение приложения");
        // Можно добавить код для сохранения состояния
    }

    public static void main(String[] args) {
        launch(args);
    }
}