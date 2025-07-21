package com.collaborativeapp.task_management_backend.dto;

import java.time.LocalDateTime;

public class TaskCreateRequest {

    private String title;
    private String description;
    private LocalDateTime dueDate;
    private Long creatorId;
    private Long projectId;

    public TaskCreateRequest() {
    }

    public TaskCreateRequest(String title, String description, LocalDateTime dueDate, Long creatorId, Long projectId) {
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.creatorId = creatorId;
        this.projectId = projectId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public Long getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(Long creatorId) {
        this.creatorId = creatorId;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    // We won't include 'id', 'completed', or 'creationTime' here,
    // as these are managed by the backend/database.
    // 'assigneeId' could be added if tasks are assigned at creation.
}