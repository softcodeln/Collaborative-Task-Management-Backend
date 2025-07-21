package com.collaborativeapp.task_management_backend.service;

import com.collaborativeapp.task_management_backend.dto.TaskCreateRequest;
import com.collaborativeapp.task_management_backend.dto.TaskUpdateRequest;
import com.collaborativeapp.task_management_backend.model.Project;
import com.collaborativeapp.task_management_backend.model.Task;
import com.collaborativeapp.task_management_backend.model.TaskStatus;
import com.collaborativeapp.task_management_backend.model.User;
import com.collaborativeapp.task_management_backend.repository.ProjectRepository;
import com.collaborativeapp.task_management_backend.repository.TaskRepository;
import com.collaborativeapp.task_management_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired; // Import Autowired (or use constructor injection)
import org.springframework.stereotype.Service; // Import Service

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service // Marks this class as a Spring Service component
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    // Constructor injection is preferred in modern Spring
    // Spring automatically injects the TaskRepository implementation
    @Autowired // Optional for a single constructor in Spring 4.3+, but can add clarity
    public TaskService(TaskRepository taskRepository, UserRepository userRepository, ProjectRepository projectRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
    }

    // Method to get all tasks
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    // Method to get a task by its ID
    public Optional<Task> getTaskById(Long id) {
        return taskRepository.findById(id);
    }

    // Method to create a new task
    public Task createTask(TaskCreateRequest request) {
        // 1. Find the creator user
        Optional<User> creatorOptional = userRepository.findById(request.getCreatorId());

        // Handle case where creator user is not found
        if (!creatorOptional.isPresent()) {
            // Throw a specific exception that could be handled in the controller or globally
            throw new IllegalArgumentException("Creator user with ID " + request.getCreatorId() + " not found");
        }
        User creator = creatorOptional.get();

        Optional<Project> projectOptional = projectRepository.findById(request.getProjectId());
        if(!projectOptional.isPresent()){
            throw new IllegalArgumentException("Project with ID " + request.getProjectId() + " not found");
        }
        Project project = projectOptional.get();

        // 2. Create a new Task entity
        Task task = new Task();

        // 3. Copy properties from the DTO
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());

        // 4. Set the relationships and backend-managed fields
        task.setCreator(creator); // Set the fetched creator user
        task.setProject(project); // Set the fetched project
        task.setStatus(TaskStatus.TODO); // Default status
        task.setCreationTime(LocalDateTime.now()); // Set creation time

        // Assignee is optional in the entity and not in this DTO

        // 5. Save the Task entity
        return taskRepository.save(task);
    }

    // Method to update an existing task
    public Task updateTask(Long id, TaskUpdateRequest request) {
        // Find the existing task
        Optional<Task> existingTaskOptional = taskRepository.findById(id);

        if (existingTaskOptional.isPresent()) {
            Task existingTask = existingTaskOptional.get();

            if(request.getTitle() != null) {
                existingTask.setTitle(request.getTitle());
            }

            if(request.getDescription() != null) {
                existingTask.setDescription(request.getDescription());
            }

            if(request.getStatus() != null) {
                existingTask.setStatus(request.getStatus());
            }

            if(request.getDueDate() != null) {
                existingTask.setDueDate(request.getDueDate());
            }

            if(request.getAssigneeId() != null) {
                // Find the assignee user
                Optional<User> assigneeOptional = userRepository.findById(request.getAssigneeId());
                // Handle case where assignee user is not found
                if(!assigneeOptional.isPresent()) {
                    // Throw a specific exception that could be handled in the controller or globally
                    throw new IllegalArgumentException("Assignee user with ID " + request.getAssigneeId() + " not found");
                }
                existingTask.setAssignee(assigneeOptional.get()); // Set the fetched assignee user
            }   else {
                existingTask.setAssignee(null); // Clear the assignee if not provided
            }

            if (request.getProjectId() != null) {
                // Find the project
                Optional<Project> projectOptional = projectRepository.findById(request.getProjectId());
                if(!projectOptional.isPresent()){
                    throw new IllegalArgumentException("Project with ID " + request.getProjectId() + " not found");
                }
                existingTask.setProject(projectOptional.get());
            }
            // We will not update creationTime or creator here!

            // Save the updated task
            return taskRepository.save(existingTask);
        } else {
            // Handle case where task is not found (e.g., throw an exception)
            // For now, let's just return null or throw a simple runtime exception
            throw new RuntimeException("Task with ID " + id + " not found");
        }
    }

    // Method to delete a task by its ID
    public void deleteTask(Long id) {
        // You might want to check if the task exists first
        taskRepository.deleteById(id);
    }

    // You would add more complex business logic methods here as your application grows
}