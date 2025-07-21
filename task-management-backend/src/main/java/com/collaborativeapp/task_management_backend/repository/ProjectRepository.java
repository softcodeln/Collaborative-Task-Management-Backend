package com.collaborativeapp.task_management_backend.repository;

import com.collaborativeapp.task_management_backend.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    // Custom query methods can be defined here if needed
    // For example, findByName(String name) to find a project by its name
    Optional<Project> findByName(String name);
}
