package com.collaborativeapp.task_management_backend.repository;

import com.collaborativeapp.task_management_backend.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository; // Optional but good practice

@Repository // Optional annotation, but clarifies intent
public interface TaskRepository extends JpaRepository<Task, Long> {

    // Spring Data JPA automatically provides implementations for standard CRUD methods:
    // save(), findById(), findAll(), deleteById(), deleteAll(), etc.

    // You can also define custom query methods here, and Spring Data JPA
    // will automatically generate the SQL based on the method name.
    // For example:
    // List<Task> findByCompleted(boolean completed);
    // List<Task> findByTitleContaining(String title);
}