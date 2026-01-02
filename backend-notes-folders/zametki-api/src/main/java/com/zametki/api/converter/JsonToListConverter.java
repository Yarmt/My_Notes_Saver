package com.zametki.api.converter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA AttributeConverter для преобразования List<String> в JSON строку и обратно.
 * Используется для хранения списков в одном поле базы данных.
 */
@Converter
public class JsonToListConverter implements AttributeConverter<List<String>, String> {

    private static final Logger logger = LoggerFactory.getLogger(JsonToListConverter.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(List<String> attribute) {
        if (attribute == null || attribute.isEmpty()) {
            return "[]"; // Возвращаем пустой JSON массив
        }

        try {
            return objectMapper.writeValueAsString(attribute);
        } catch (JsonProcessingException e) {
            logger.error("Ошибка сериализации списка в JSON: {}", e.getMessage());
            return "[]"; // Возвращаем пустой массив в случае ошибки
        }
    }

    @Override
    public List<String> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) {
            return new ArrayList<>();
        }

        // Если строка не является JSON массивом, возвращаем список с одним элементом
        if (!dbData.trim().startsWith("[")) {
            List<String> singleItemList = new ArrayList<>();
            singleItemList.add(dbData);
            return singleItemList;
        }

        try {
            List<String> result = objectMapper.readValue(dbData, new TypeReference<List<String>>() {});
            return result != null ? result : new ArrayList<>();
        } catch (IOException e) {
            logger.warn("Ошибка десериализации JSON в список: {}. Возвращаю пустой список.", e.getMessage());
            return new ArrayList<>();
        }
    }
}




