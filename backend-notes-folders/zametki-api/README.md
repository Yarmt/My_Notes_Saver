# Zametki API

Spring Boot REST API для системы заметок.

## Требования

- Java 17 или выше
- Maven 3.6+

## Зависимости

- Spring Boot 3.3.4
- Spring Web
- Spring Data JPA
- H2 Database
- Spring Boot DevTools

## Запуск приложения

```bash
mvn spring-boot:run
```

Приложение будет доступно по адресу: http://localhost:8080

## API Endpoints

- GET /api/hello - Проверка работы API

## H2 Database Console

Во время разработки доступна H2 консоль по адресу: http://localhost:8080/h2-console

Параметры подключения:
- JDBC URL: jdbc:h2:mem:zametki
- Username: sa
- Password: password

## Структура проекта

```
zametki-api/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/zametki/api/
│   │   │       ├── ZametkiApiApplication.java
│   │   │       └── HelloController.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/
│           └── com/zametki/api/
│               └── ZametkiApiApplicationTests.java
├── pom.xml
└── README.md
```




