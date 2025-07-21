package com.collaborativeapp.task_management_backend.controller;

import com.collaborativeapp.task_management_backend.dto.TaskCreateRequest;
import com.collaborativeapp.task_management_backend.dto.TaskUpdateRequest;
import com.collaborativeapp.task_management_backend.model.Task;
import com.collaborativeapp.task_management_backend.repository.UserRepository;
import com.collaborativeapp.task_management_backend.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus; // Import HttpStatus
import org.springframework.http.ResponseEntity; // Import ResponseEntity
import org.springframework.web.bind.annotation.*; // Import all Spring Web annotations

import java.util.List;
import java.util.Optional;

@RestController // Marks this class as a REST Controller, automatically serializes return values to JSON
@RequestMapping("/api/tasks") // Base path for all endpoints in this controller
public class TaskController {

    private final TaskService taskService;

    // Inject the TaskService
    @Autowired
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // Endpoint to get all tasks
    // GET http://localhost:8080/api/tasks
    @GetMapping
    public List<Task> getAllTasks() {
        return taskService.getAllTasks();
    }

    // Endpoint to get a task by ID
    // GET http://localhost:8080/api/tasks/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long id) {
        Optional<Task> task = taskService.getTaskById(id);
        return task.map(ResponseEntity::ok) // If task is present, return 200 OK with the task
                .orElseGet(() -> ResponseEntity.notFound().build()); // If not found, return 404 Not Found
    }

    // Endpoint to create a new task using the DTO
    // POST http://localhost:8080/api/tasks
    // Request Body should contain TaskCreateRequest object in JSON format
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // Set response status to 201 Created on success
    public Task createTask(@RequestBody TaskCreateRequest request) {
        return taskService.createTask(request);
    }

    // Endpoint to update an existing task
    // PUT http://localhost:8080/api/tasks/{id}
    // Request Body should contain the updated Task object in JSON format
    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(@PathVariable Long id, @RequestBody TaskUpdateRequest request) {
        try {
            Task result = taskService.updateTask(id, request);
            return ResponseEntity.ok(result); // Return 200 OK with the updated task
        } catch (RuntimeException e) {
            // Handle the case where the task was not found (based on our simple service logic)
            return ResponseEntity.notFound().build(); // Return 404 Not Found
        }
    }

    // Endpoint to delete a task by ID
    // DELETE http://localhost:8080/api/tasks/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // Set response status to 204 No Content on successful deletion
    public void deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
    }

    // You would add more endpoints here for other task-related operations
}