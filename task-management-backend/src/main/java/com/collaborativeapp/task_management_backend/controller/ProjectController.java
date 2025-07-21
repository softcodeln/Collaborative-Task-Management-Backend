package com.collaborativeapp.task_management_backend.controller;

import com.collaborativeapp.task_management_backend.model.Project; // Import Project entity
import com.collaborativeapp.task_management_backend.service.ProjectService; // Import ProjectService
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController // Marks this as a REST Controller
@RequestMapping("/api/projects") // Base path for project endpoints
public class ProjectController {

    private final ProjectService projectService;

    // Inject the ProjectService
    @Autowired
    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    // Endpoint to get all projects
    // GET http://localhost:8080/api/projects
    @GetMapping
    public List<Project> getAllProjects() {
        return projectService.getAllProjects();
    }

    // Endpoint to get a project by ID
    // GET http://localhost:8080/api/projects/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Project> getProjectById(@PathVariable Long id) {
        Optional<Project> project = projectService.getProjectById(id);
        return project.map(ResponseEntity::ok) // If project is present, return 200 OK
                .orElseGet(() -> ResponseEntity.notFound().build()); // If not found, return 404 Not Found
    }

    // Endpoint to create a new project
    // POST http://localhost:8080/api/projects
    // Request Body should contain Project object (name, description) in JSON
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // Return 201 Created
    public Project createProject(@RequestBody Project project) {
        // The service handles basic creation (add validation later)
        return projectService.createProject(project);
    }

    // TODO: Add PUT and DELETE endpoints for projects later, considering
    // who should be authorized to perform these actions.

    // You can add more specific project-related endpoints here, e.g.,
    // @GetMapping("/by-name") // Example: GET /api/projects/by-name?name=ProjectX
    // public ResponseEntity<Project> getProjectByName(@RequestParam String name) { ... }
}