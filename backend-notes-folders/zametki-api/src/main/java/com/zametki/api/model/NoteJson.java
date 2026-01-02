package com.zametki.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.zametki.api.converter.JsonToListConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Альтернативная версия Note с использованием JSON конвертера для списков.
 * В этом случае attachments и links хранятся как JSON в одном поле базы данных.
 */
@Entity
@Table(name = "notes_json")
public class NoteJson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Группа не может быть null")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    @JsonIgnore
    private Group group;

    @NotBlank(message = "Содержание заметки не может быть пустым")
    @Column(columnDefinition = "TEXT")
    private String content;

    @Convert(converter = JsonToListConverter.class)
    @Column(columnDefinition = "TEXT")
    private List<String> attachments = new ArrayList<>();

    @Convert(converter = JsonToListConverter.class)
    @Column(columnDefinition = "TEXT")
    private List<String> links = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "scheduled_at")
    private LocalDateTime scheduledAt;

    @Column(name = "is_scheduled", nullable = false)
    private Boolean isScheduled = false;

    // Конструкторы
    public NoteJson() {
    }

    public NoteJson(String content, Group group) {
        this.content = content;
        this.group = group;
    }

    public NoteJson(String content, Group group, List<String> attachments, List<String> links) {
        this.content = content;
        this.group = group;
        this.attachments = attachments != null ? new ArrayList<>(attachments) : new ArrayList<>();
        this.links = links != null ? new ArrayList<>(links) : new ArrayList<>();
    }

    // Геттеры и сеттеры
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Group getGroup() {
        return group;
    }

    public void setGroup(Group group) {
        this.group = group;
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
        this.attachments = attachments != null ? attachments : new ArrayList<>();
    }

    public List<String> getLinks() {
        return links;
    }

    public void setLinks(List<String> links) {
        this.links = links != null ? links : new ArrayList<>();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
        this.isScheduled = (scheduledAt != null);
    }

    public Boolean getIsScheduled() {
        return isScheduled;
    }

    public void setIsScheduled(Boolean isScheduled) {
        this.isScheduled = isScheduled != null ? isScheduled : false;
    }

    // Вспомогательные методы для работы со списками
    public void addAttachment(String attachment) {
        if (this.attachments == null) {
            this.attachments = new ArrayList<>();
        }
        this.attachments.add(attachment);
    }

    public void removeAttachment(String attachment) {
        if (this.attachments != null) {
            this.attachments.remove(attachment);
        }
    }

    public void addLink(String link) {
        if (this.links == null) {
            this.links = new ArrayList<>();
        }
        this.links.add(link);
    }

    public void removeLink(String link) {
        if (this.links != null) {
            this.links.remove(link);
        }
    }

    // Вспомогательные методы для расписания
    public boolean isScheduledForFuture() {
        return isScheduled && scheduledAt != null && scheduledAt.isAfter(LocalDateTime.now());
    }

    public boolean isOverdue() {
        return isScheduled && scheduledAt != null && scheduledAt.isBefore(LocalDateTime.now());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NoteJson noteJson = (NoteJson) o;
        return Objects.equals(id, noteJson.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "NoteJson{" +
                "id=" + id +
                ", content='" + (content != null && content.length() > 50 ? content.substring(0, 50) + "..." : content) + '\'' +
                ", groupId=" + (group != null ? group.getId() : null) +
                ", attachmentsCount=" + (attachments != null ? attachments.size() : 0) +
                ", linksCount=" + (links != null ? links.size() : 0) +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", scheduledAt=" + scheduledAt +
                ", isScheduled=" + isScheduled +
                '}';
    }
}




