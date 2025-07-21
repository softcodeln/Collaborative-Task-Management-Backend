package com.collaborativeapp.task_management_backend.service; // Adjust package if needed

import com.collaborativeapp.task_management_backend.model.Project; // Import Project entity
import com.collaborativeapp.task_management_backend.repository.ProjectRepository; // Import ProjectRepository
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProjectServiceTest {

    @InjectMocks
    private ProjectService projectService;

    @Mock
    private ProjectRepository projectRepository;

    // Example Project for testing
    private Project testProject;

    @BeforeEach
    void setUp() {
        testProject = new Project();
        testProject.setId(1L);
        testProject.setName("Test Project");
        testProject.setDescription("This is a test project");
        // Add other relevant fields
    }

    @Test
    void testGetAllProjects_ReturnsAllProjects() {
        // Arrange
        List<Project> projects = Arrays.asList(new Project(), new Project());
        when(projectRepository.findAll()).thenReturn(projects);

        // Act
        List<Project> result = projectService.getAllProjects();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(projectRepository).findAll();
    }

    @Test
    void testGetProjectById_ProjectFound() {
        // Arrange
        Long projectId = 1L;
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));

        // Act
        Optional<Project> result = projectService.getProjectById(projectId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(testProject.getName(), result.get().getName());
        verify(projectRepository).findById(projectId);
    }

    @Test
    void testGetProjectById_ProjectNotFound() {
        // Arrange
        Long projectId = 2L;
        when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

        // Act
        Optional<Project> result = projectService.getProjectById(projectId);

        // Assert
        assertFalse(result.isPresent());
        verify(projectRepository).findById(projectId);
    }

    @Test
    void testCreateProject_ProjectCreated() {
        // Arrange
        Project newProject = new Project();
        newProject.setName("Test Project");
        when(projectRepository.save(any(Project.class))).thenReturn(testProject); // Mock save to return our testProject

        // Act
        Project createdProject = projectService.createProject(newProject);

        // Assert
        assertNotNull(createdProject);
        assertEquals(testProject.getId(), createdProject.getId());
        assertEquals(newProject.getName(), createdProject.getName());
        verify(projectRepository).save(any(Project.class));
    }

    // TODO: Add tests for updateProject and deleteProject, including not found scenarios if applicable.
}