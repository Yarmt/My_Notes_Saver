package com.zametki.api.dto;

/**
 * DTO для статистики системы.
 */
public class StatisticsDTO {

    private long totalFolders;
    private long totalGroups;
    private long totalNotes;
    private long scheduledNotes;
    private long notesWithAttachments;
    private long notesWithLinks;
    private long overdueNotes;

    // Конструкторы
    public StatisticsDTO() {
    }

    public StatisticsDTO(long totalFolders, long totalGroups, long totalNotes, long scheduledNotes,
                        long notesWithAttachments, long notesWithLinks, long overdueNotes) {
        this.totalFolders = totalFolders;
        this.totalGroups = totalGroups;
        this.totalNotes = totalNotes;
        this.scheduledNotes = scheduledNotes;
        this.notesWithAttachments = notesWithAttachments;
        this.notesWithLinks = notesWithLinks;
        this.overdueNotes = overdueNotes;
    }

    // Геттеры и сеттеры
    public long getTotalFolders() {
        return totalFolders;
    }

    public void setTotalFolders(long totalFolders) {
        this.totalFolders = totalFolders;
    }

    public long getTotalGroups() {
        return totalGroups;
    }

    public void setTotalGroups(long totalGroups) {
        this.totalGroups = totalGroups;
    }

    public long getTotalNotes() {
        return totalNotes;
    }

    public void setTotalNotes(long totalNotes) {
        this.totalNotes = totalNotes;
    }

    public long getScheduledNotes() {
        return scheduledNotes;
    }

    public void setScheduledNotes(long scheduledNotes) {
        this.scheduledNotes = scheduledNotes;
    }

    public long getNotesWithAttachments() {
        return notesWithAttachments;
    }

    public void setNotesWithAttachments(long notesWithAttachments) {
        this.notesWithAttachments = notesWithAttachments;
    }

    public long getNotesWithLinks() {
        return notesWithLinks;
    }

    public void setNotesWithLinks(long notesWithLinks) {
        this.notesWithLinks = notesWithLinks;
    }

    public long getOverdueNotes() {
        return overdueNotes;
    }

    public void setOverdueNotes(long overdueNotes) {
        this.overdueNotes = overdueNotes;
    }

    @Override
    public String toString() {
        return "StatisticsDTO{" +
                "totalFolders=" + totalFolders +
                ", totalGroups=" + totalGroups +
                ", totalNotes=" + totalNotes +
                ", scheduledNotes=" + scheduledNotes +
                ", notesWithAttachments=" + notesWithAttachments +
                ", notesWithLinks=" + notesWithLinks +
                ", overdueNotes=" + overdueNotes +
                '}';
    }
}




