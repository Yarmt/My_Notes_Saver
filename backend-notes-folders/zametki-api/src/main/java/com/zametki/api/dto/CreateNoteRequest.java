package com.zametki.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO для запроса на создание заметки.
 */
public class CreateNoteRequest {

    @NotNull(message = "ID группы не может быть null")
    private Long groupId;

    @NotBlank(message = "Содержание заметки не может быть пустым")
    private String content;

    private List<String> attachments;
    private List<String> links;
    private LocalDateTime scheduledAt;

    // Конструкторы
    public CreateNoteRequest() {
    }

    public CreateNoteRequest(Long groupId, String content) {
        this.groupId = groupId;
        this.content = content;
    }

    public CreateNoteRequest(Long groupId, String content, List<String> attachments, List<String> links) {
        this.groupId = groupId;
        this.content = content;
        this.attachments = attachments;
        this.links = links;
    }

    // Геттеры и сеттеры
    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public List<String> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<String> attachments) {
        this.attachments = attachments;
    }

    public List<String> getLinks() {
        return links;
    }

    public void setLinks(List<String> links) {
        this.links = links;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    @Override
    public String toString() {
        return "CreateNoteRequest{" +
                "groupId=" + groupId +
                ", content='" + (content != null && content.length() > 50 ? content.substring(0, 50) + "..." : content) + '\'' +
                ", attachmentsCount=" + (attachments != null ? attachments.size() : 0) +
                ", linksCount=" + (links != null ? links.size() : 0) +
                ", scheduledAt=" + scheduledAt +
                '}';
    }
}




