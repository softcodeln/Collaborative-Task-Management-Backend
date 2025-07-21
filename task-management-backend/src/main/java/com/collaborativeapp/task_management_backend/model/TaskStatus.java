package com.collaborativeapp.task_management_backend.model;

public enum TaskStatus {
    TODO,           // Task is planned, but not started
    IN_PROGRESS,    // Task is currently being worked on
    DONE,           // Task is completed
    CANCELLED       // Task is cancelled
}
