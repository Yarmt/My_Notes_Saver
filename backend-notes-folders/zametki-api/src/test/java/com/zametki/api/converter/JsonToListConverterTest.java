package com.zametki.api.converter;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonToListConverterTest {

    private final JsonToListConverter converter = new JsonToListConverter();

    @Test
    void testConvertToDatabaseColumn_EmptyList() {
        List<String> list = new ArrayList<>();
        String result = converter.convertToDatabaseColumn(list);
        assertEquals("[]", result);
    }

    @Test
    void testConvertToDatabaseColumn_NullList() {
        String result = converter.convertToDatabaseColumn(null);
        assertEquals("[]", result);
    }

    @Test
    void testConvertToDatabaseColumn_WithItems() {
        List<String> list = Arrays.asList("item1", "item2", "item3");
        String result = converter.convertToDatabaseColumn(list);
        assertEquals("[\"item1\",\"item2\",\"item3\"]", result);
    }

    @Test
    void testConvertToEntityAttribute_EmptyJson() {
        List<String> result = converter.convertToEntityAttribute("[]");
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testConvertToEntityAttribute_NullValue() {
        List<String> result = converter.convertToEntityAttribute(null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testConvertToEntityAttribute_EmptyString() {
        List<String> result = converter.convertToEntityAttribute("");
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testConvertToEntityAttribute_WithItems() {
        String json = "[\"item1\",\"item2\",\"item3\"]";
        List<String> result = converter.convertToEntityAttribute(json);
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("item1", result.get(0));
        assertEquals("item2", result.get(1));
        assertEquals("item3", result.get(2));
    }

    @Test
    void testConvertToEntityAttribute_InvalidJson() {
        // Должен вернуть пустой список при ошибке десериализации
        List<String> result = converter.convertToEntityAttribute("invalid json");
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testConvertToEntityAttribute_SingleString() {
        // Если строка не начинается с [, то возвращается список с одним элементом
        List<String> result = converter.convertToEntityAttribute("single item");
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("single item", result.get(0));
    }

    @Test
    void testRoundTripConversion() {
        // Проверка, что конвертация туда-обратно работает корректно
        List<String> original = Arrays.asList("test1", "test2", "тест3");

        String dbValue = converter.convertToDatabaseColumn(original);
        List<String> restored = converter.convertToEntityAttribute(dbValue);

        assertEquals(original, restored);
    }
}




