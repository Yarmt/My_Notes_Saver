package com.zametki.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zametki.api.dto.ApiResponse;
import com.zametki.api.dto.CreateFolderRequest;
import com.zametki.api.dto.FolderDTO;
import com.zametki.api.service.FolderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FolderController.class)
class FolderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FolderService folderService;

    @Test
    void getAllFolders_ShouldReturnFoldersList() throws Exception {
        // Given
        FolderDTO folder1 = createFolderDTO(1L, "Папка 1");
        FolderDTO folder2 = createFolderDTO(2L, "Папка 2");
        List<FolderDTO> folders = Arrays.asList(folder1, folder2);

        when(folderService.getAllFolders()).thenReturn(
            Arrays.asList(createFolder(1L, "Папка 1"), createFolder(2L, "Папка 2"))
        );

        // When & Then
        mockMvc.perform(get("/api/folders"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Папки успешно получены"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    @Test
    void createFolder_ShouldReturnCreatedFolder() throws Exception {
        // Given
        CreateFolderRequest request = new CreateFolderRequest("Новая папка");
        FolderDTO createdFolder = createFolderDTO(1L, "Новая папка");

        when(folderService.createFolder(eq("Новая папка"), eq(null)))
                .thenReturn(createFolder(1L, "Новая папка"));

        // When & Then
        mockMvc.perform(post("/api/folders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Папка успешно создана"))
                .andExpect(jsonPath("$.data.name").value("Новая папка"));
    }

    @Test
    void createFolder_WithValidationError_ShouldReturnBadRequest() throws Exception {
        // Given - пустое имя
        CreateFolderRequest request = new CreateFolderRequest("");

        // When & Then
        mockMvc.perform(post("/api/folders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void getFolderById_ShouldReturnFolder() throws Exception {
        // Given
        FolderDTO folder = createFolderDTO(1L, "Тестовая папка");

        when(folderService.getFolderById(1L)).thenReturn(createFolder(1L, "Тестовая папка"));

        // When & Then
        mockMvc.perform(get("/api/folders/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Тестовая папка"));
    }

    @Test
    void getFolderById_NotFound_ShouldReturn404() throws Exception {
        // Given
        when(folderService.getFolderById(999L)).thenReturn(null);

        // When & Then
        mockMvc.perform(get("/api/folders/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Папка с ID 999 не найдена"));
    }

    @Test
    void deleteFolder_ShouldReturnNoContent() throws Exception {
        // Given
        when(folderService.getFolderById(1L)).thenReturn(createFolder(1L, "Папка для удаления"));

        // When & Then
        mockMvc.perform(delete("/api/folders/1"))
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Папка успешно удалена"));
    }

    @Test
    void deleteFolder_NotFound_ShouldReturn404() throws Exception {
        // Given
        when(folderService.getFolderById(999L)).thenReturn(null);

        // When & Then
        mockMvc.perform(delete("/api/folders/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    // Вспомогательные методы для создания тестовых данных
    private FolderDTO createFolderDTO(Long id, String name) {
        FolderDTO dto = new FolderDTO();
        dto.setId(id);
        dto.setName(name);
        dto.setCreatedAt(LocalDateTime.now());
        dto.setUpdatedAt(LocalDateTime.now());
        return dto;
    }

    private com.zametki.api.model.Folder createFolder(Long id, String name) {
        com.zametki.api.model.Folder folder = new com.zametki.api.model.Folder();
        folder.setId(id);
        folder.setName(name);
        folder.setCreatedAt(LocalDateTime.now());
        folder.setUpdatedAt(LocalDateTime.now());
        return folder;
    }
}




