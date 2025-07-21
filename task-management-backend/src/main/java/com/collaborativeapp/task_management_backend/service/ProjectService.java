package com.collaborativeapp.task_management_backend.service;

import com.collaborativeapp.task_management_backend.model.Project; // Import Project entity
import com.collaborativeapp.task_management_backend.repository.ProjectRepository; // Import ProjectRepository
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service; // Import Service

import java.util.List;
import java.util.Optional;

@Service // Marks this class as a Spring Service component
public class ProjectService {

    private final ProjectRepository projectRepository;

    // Inject the ProjectRepository
    @Autowired
    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    // Method to create a new project
    public Project createProject(Project project) {
        // TODO: Add validation (e.g., check if project name already exists)
        project.setCreationDate();
        return projectRepository.save(project);
    }

    // Method to get a project by ID
    public Optional<Project> getProjectById(Long id) {
        return projectRepository.findById(id);
    }

    // Method to get a project by name (using the custom repository method)
    public Optional<Project> getProjectByName(String name) {
        return projectRepository.findByName(name);
    }


    // Method to get all projects
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    // Method to update an existing project (basic version)
    public Project updateProject(Long id, Project updatedProjectDetails) {
        Optional<Project> existingProjectOptional = projectRepository.findById(id);

        if (existingProjectOptional.isPresent()) {
            Project existingProject = existingProjectOptional.get();

            // Update fields (consider which fields should be updatable)
            existingProject.setName(updatedProjectDetails.getName());
            existingProject.setDescription(updatedProjectDetails.getDescription());
            // Update other fields as you add them

            return projectRepository.save(existingProject);
        } else {
            throw new RuntimeException("Project with ID " + id + " not found");
        }
    }

    // Method to delete a project
    public void deleteProject(Long id) {
        projectRepository.deleteById(id);
    }

    // Add more complex project-related business logic methods here
    // e.g., add a user to a project, get tasks within a project
}