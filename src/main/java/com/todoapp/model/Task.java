package com.todoapp.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Task {

    private static final String DELIMITER = "|";
    private static final String DELIMITER_REGEX = "\\|";
    private static final DateTimeFormatter CREATED_AT_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String id;
    private String title;
    private String description;
    private String dueDate;
    private String priority;
    private boolean completed;
    private String createdAt;

    public Task(String title, String description, String dueDate, String priority) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority;
        this.completed = false;
        this.createdAt = LocalDateTime.now().format(CREATED_AT_FORMATTER);
    }

    public Task(String id, String title, String description, String dueDate,
                String priority, boolean completed, String createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority;
        this.completed = completed;
        this.createdAt = createdAt;
    }

    public static Task fromString(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }
        String[] parts = line.split(DELIMITER_REGEX, -1);
        if (parts.length < 7) {
            return null;
        }
        try {
            String id = parts[0].trim();
            String title = parts[1].trim();
            String description = parts[2].trim();
            String dueDate = parts[3].trim();
            String priority = parts[4].trim();
            boolean completed = Boolean.parseBoolean(parts[5].trim());
            String createdAt = parts[6].trim();
            return new Task(id, title, description, dueDate, priority, completed, createdAt);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public String toString() {
        return String.join(DELIMITER,
                id,
                title,
                description,
                dueDate,
                priority,
                String.valueOf(completed),
                createdAt);
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getDueDate() { return dueDate; }
    public String getPriority() { return priority; }
    public boolean isCompleted() { return completed; }
    public String getCreatedAt() { return createdAt; }

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
